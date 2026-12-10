package com.zapt.notiflogger.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.zapt.notiflogger.Prefs
import com.zapt.notiflogger.Store
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Logs each incoming notification into [Store]. Same component name as 1.0.0, so access stays granted. */
class ZaptNotificationListenerService : NotificationListenerService() {

    private val worker = Executors.newSingleThreadExecutor()
    private var lastPrune = 0L

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg == packageName) return
        val n = sbn.notification ?: return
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

                val x = extract(n, extras)
                if (x.title.isBlank() && x.body.isBlank()) return@execute
                val time = sbn.postTime.takeIf { it > 0 } ?: System.currentTimeMillis()
                if (Prefs.on(c, Prefs.SKIP_DUPES) && Store.isRepeat(c, pkg, x.title, x.body, time, 10_000L)) return@execute

                Store.add(c, pkg, appName(c, pkg), x.title, x.body, x.sub, x.convo, time)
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
