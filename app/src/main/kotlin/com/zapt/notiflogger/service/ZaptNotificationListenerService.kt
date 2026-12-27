package com.zapt.notiflogger.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.zapt.notiflogger.Pics
import com.zapt.notiflogger.Prefs
import com.zapt.notiflogger.Store
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Logs each incoming notification into [Store]. Same component name as 1.0.0, so access stays granted. */
class ZaptNotificationListenerService : NotificationListenerService() {

    private val worker = Executors.newSingleThreadExecutor()
    private var lastPrune = 0L

    override fun onListenerConnected() {
        com.zapt.notiflogger.Updater.schedule(this, false)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        val n = sbn.notification ?: return
        // Zapt's own notifications are skipped, except the test ones from Settings.
        if (pkg == packageName && n.channelId != com.zapt.notiflogger.TestNotifs.CHANNEL) return
        val flags = n.flags

        // Group summaries ("3 new messages") repeat what their children already said.
        if ((flags and Notification.FLAG_GROUP_SUMMARY) != 0) return
        val extras = n.extras ?: Bundle.EMPTY
        // Progress bars (downloads, transfers) tick many times a second.
        if (extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0) > 0 || extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)) return

        val c = applicationContext
        worker.execute {
            try {
                if (!Prefs.on(c, Prefs.ENABLED)) return@execute
                if (pkg in Prefs.muted(c)) return@execute
                val ongoing = (flags and Notification.FLAG_ONGOING_EVENT) != 0 || (flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
                if (ongoing && Prefs.on(c, Prefs.SKIP_ONGOING)) return@execute

                val time = sbn.postTime.takeIf { it > 0 } ?: System.currentTimeMillis()
                if (!chat(c, sbn, n, extras)) {
                    val x = extract(n, extras)
                    if (x.title.isBlank() && x.body.isBlank()) return@execute
                    if (Prefs.on(c, Prefs.SKIP_DUPES) && Store.isRepeat(c, pkg, x.title, x.body, time, 10_000L)) return@execute
                    val avatar = Pics.keep(c, squareLarge(c, n), "a_", 1024)
                    Store.add(c, pkg, appName(c, pkg), x.title, x.body, x.sub, x.convo, time, avatar = avatar, pic = picture(c, extras))
                }
                prune(c)
            } catch (_: Throwable) {
            }
        }
    }

    private fun prune(c: Context) {
        val days = Prefs.retention(c)
        if (days <= 0) return
        val now = System.currentTimeMillis()
        if (now - lastPrune < TimeUnit.HOURS.toMillis(6)) return
        lastPrune = now
        Store.deleteOlder(c, now - TimeUnit.DAYS.toMillis(days.toLong()))
    }

    /**
     * Chat apps (MessagingStyle): every message in the notification is logged once, by sender and
     * time. When the app later shows the same message with other text, the sender deleted or edited
     * it: the original stays in the log, tagged. Works in any language. Returns false for other
     * notifications.
     */
    private fun chat(c: Context, sbn: StatusBarNotification, n: Notification, extras: Bundle): Boolean {
        val style = try {
            NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(n)
        } catch (_: Throwable) {
            null
        } ?: return false
        val msgs = style.messages
        if (msgs.isEmpty()) return false
        val pkg = sbn.packageName
        val convo = style.conversationTitle?.toString()?.trim().orEmpty()
        val sub = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()
        val group = squareLarge(c, n)
        for (m in msgs) {
            val p = m.person ?: continue                       // no person: a message you sent
            val sender = p.name?.toString()?.trim().orEmpty()
            val text = m.text?.toString()?.trim().orEmpty()
            val image = m.dataMimeType?.startsWith("image/") == true && m.dataUri != null
            if (text.isEmpty() && !image) continue
            val key = sbn.key + "|" + sender + "|" + m.timestamp
            val known = Store.byKey(c, key)
            if (known != null) {
                if (text.isNotEmpty() && text != known.body && text != known.now) {
                    Store.retag(c, known.id, if (looksDeleted(text)) Store.DELETED else Store.EDITED, text)
                }
                continue
            }
            val title = when {
                convo.isNotEmpty() && sender.isNotEmpty() && convo != sender -> "$convo · $sender"
                sender.isNotEmpty() -> sender
                else -> extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
            }
            val photo = try { p.icon?.loadDrawable(c) } catch (_: Throwable) { null }
            val avatar = if (photo != null) Pics.keep(c, photo, "a_", 1024) else if (convo.isEmpty()) Pics.keep(c, group, "a_", 1024) else ""
            val pic = if (image) {
                try {
                    c.contentResolver.openInputStream(m.dataUri!!)?.use { BitmapFactory.decodeStream(it) }
                        ?.let { Pics.keep(c, it, "p_", 4096) }.orEmpty()
                } catch (_: Throwable) {
                    ""
                }
            } else ""
            val time = m.timestamp.takeIf { it > 0 } ?: sbn.postTime
            Store.add(c, pkg, appName(c, pkg), title, text, sub, convo, time, mkey = key, avatar = avatar, pic = pic)
        }
        return true
    }

    /** The notification's large icon when it is a photo (about square), not a banner. */
    private fun squareLarge(c: Context, n: Notification): Drawable? = try {
        n.getLargeIcon()?.loadDrawable(c)?.takeIf {
            val ar = it.intrinsicWidth / maxOf(1f, it.intrinsicHeight.toFloat())
            ar in 0.8f..1.25f
        }
    } catch (_: Throwable) {
        null
    }

    /** The big picture of a picture notification (screenshots, photos, deliveries). */
    private fun picture(c: Context, extras: Bundle): String {
        val b = try {
            @Suppress("DEPRECATION")
            extras.getParcelable(Notification.EXTRA_PICTURE) as? Bitmap
        } catch (_: Throwable) {
            null
        }
        if (b != null) return Pics.keep(c, b, "p_", 4096)
        val icon = try {
            extras.getParcelable(Notification.EXTRA_PICTURE_ICON, Icon::class.java)
        } catch (_: Throwable) {
            null
        }
        return Pics.keep(c, try { icon?.loadDrawable(c) } catch (_: Throwable) { null }, "p_", 4096)
    }

    private class Content(val title: String, val body: String, val sub: String, val convo: String)

    private fun extract(n: Notification, extras: Bundle): Content {
        fun cs(key: String) = extras.getCharSequence(key)?.toString()?.trim().orEmpty()
        val convo = cs(Notification.EXTRA_CONVERSATION_TITLE)
        val sub = cs(Notification.EXTRA_SUB_TEXT)

        // Chat apps: the newest message and who sent it.
        val last = try {
            NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(n)?.messages?.lastOrNull()
        } catch (_: Throwable) {
            null
        }
        if (last != null) {
            val sender = last.person?.name?.toString()?.trim().orEmpty()
            val title = when {
                convo.isNotEmpty() && sender.isNotEmpty() && convo != sender -> "$convo · $sender"
                sender.isNotEmpty() -> sender
                else -> cs(Notification.EXTRA_TITLE)
            }
            return Content(title, last.text?.toString()?.trim().orEmpty(), sub, convo)
        }

        val big = cs(Notification.EXTRA_BIG_TEXT)
        val lines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.joinToString("\n") { it.toString().trim() }?.trim().orEmpty()
        val body = when {
            big.isNotEmpty() -> big
            lines.isNotEmpty() -> lines
            else -> cs(Notification.EXTRA_TEXT)
        }
        return Content(cs(Notification.EXTRA_TITLE), body, sub, convo)
    }

    override fun onDestroy() {
        super.onDestroy()
        worker.shutdown()
    }

    companion object {
        /** "This message was deleted" in the languages chat apps use, short texts only. */
        private val DELETED_WORDS = Regex(
            "deleted|removed|silindi|kaldırıldı|gelöscht|eliminad|supprim|eliminat|удален|удалён|apagad|dihapus|usunięt|verwijderd|" +
                "törölt|smazán|șters|διαγράφ|已删除|已刪除|削除|삭제|حذف|נמחק|ลบ|đã xóa|हटा|видалено|изтрито|izbrisan|slettet|raderat|poistettu",
            RegexOption.IGNORE_CASE,
        )

        fun looksDeleted(text: String) = text.length <= 80 && DELETED_WORDS.containsMatchIn(text)

        private val names = java.util.concurrent.ConcurrentHashMap<String, String>()

        fun appName(c: Context, pkg: String): String = names.getOrPut(pkg) {
            try {
                val pm = c.packageManager
                pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
            } catch (_: PackageManager.NameNotFoundException) {
                pkg
            }
        }

        fun enabled(c: Context): Boolean {
            val list = android.provider.Settings.Secure.getString(c.contentResolver, "enabled_notification_listeners") ?: return false
            val me = ComponentName(c, ZaptNotificationListenerService::class.java)
            return list.split(':').any { it.equals(me.flattenToString(), true) || it.equals(me.flattenToShortString(), true) }
        }

        fun rebind(c: Context) {
            try {
                requestRebind(ComponentName(c, ZaptNotificationListenerService::class.java))
            } catch (_: Exception) {
            }
        }
    }
}
