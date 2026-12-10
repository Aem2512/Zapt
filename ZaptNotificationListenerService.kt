package com.zapt.notiflogger.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.zapt.notiflogger.ZaptApp
import com.zapt.notiflogger.data.NotificationEntity
import com.zapt.notiflogger.util.AppInfoCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class ZaptNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastPruneTime: Long = 0L

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg == applicationContext.packageName) return

        val notification = sbn.notification ?: return
        val flags = notification.flags

        // Skip empty group summary wrappers ("3 new messages")
        if ((flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val extras = notification.extras ?: Bundle.EMPTY

        // Skip active progress-bar ticks (downloads, file transfers)
        val progressMax = extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
        val progressIndeterminate = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
        if (progressMax > 0 || progressIndeterminate) return

        serviceScope.launch {
            val app = application as ZaptApp
            val settings = app.preferences.currentSettings()
            if (!settings.loggingEnabled) return@launch
            if (settings.ignoredPackages.contains(pkg)) return@launch

            val isOngoing = (flags and Notification.FLAG_ONGOING_EVENT) != 0 ||
                (flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
            if (settings.ignoreOngoing && isOngoing) return@launch

            val extracted = extractContent(notification, extras)
            if (extracted.title.isBlank() && extracted.text.isBlank()) return@launch

            val dao = app.database.notificationDao()
            val now = sbn.postTime.takeIf { it > 0 } ?: System.currentTimeMillis()

            // Deduplicate identical notifications posted within 10 seconds
            val duplicates = dao.countRecentDuplicates(
                pkg = pkg,
                title = extracted.title,
                text = extracted.text,
                sinceTime = now - 10_000L
            )
            if (duplicates > 0) return@launch

            val appName = AppInfoCache.getAppName(applicationContext, pkg)
            dao.insert(
                NotificationEntity(
                    packageName = pkg,
                    appName = appName,
                    title = extracted.title,
                    text = extracted.text,
                    subText = extracted.subText,
                    conversationTitle = extracted.conversationTitle,
                    postTime = now
                )
            )

            maybePruneOldEntries(settings.retentionDays)
        }
    }

    private suspend fun maybePruneOldEntries(retentionDays: Int) {
        if (retentionDays <= 0) return
        val now = System.currentTimeMillis()
        if (now - lastPruneTime < TimeUnit.HOURS.toMillis(6)) return
        lastPruneTime = now
        val cutoff = now - TimeUnit.DAYS.toMillis(retentionDays.toLong())
        (application as ZaptApp).database.notificationDao().deleteOlderThan(cutoff)
    }

    private data class ExtractedContent(
        val title: String,
        val text: String,
        val subText: String,
        val conversationTitle: String
    )

    private fun extractContent(notification: Notification, extras: Bundle): ExtractedContent {
        val conversationTitle = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)
            ?.toString()?.trim().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)
            ?.toString()?.trim().orEmpty()

        // Prefer MessagingStyle last message for chat apps (WhatsApp, Telegram, Instagram)
        val messagingStyle = NotificationCompat.MessagingStyle
            .extractMessagingStyleFromNotification(notification)
        val lastMessage = messagingStyle?.messages?.lastOrNull()

        if (lastMessage != null) {
            val sender = lastMessage.person?.name?.toString()?.trim().orEmpty()
            val msgText = lastMessage.text?.toString()?.trim().orEmpty()
            val title = when {
                conversationTitle.isNotEmpty() && sender.isNotEmpty() && conversationTitle != sender ->
                    "$conversationTitle · $sender"
                sender.isNotEmpty() -> sender
                else -> extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
            }
            return ExtractedContent(
                title = title,
                text = msgText,
                subText = subText,
                conversationTitle = conversationTitle
            )
        }

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()
        val normalText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val textLines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.joinToString("\n") { it.toString().trim() }
            ?.trim()
            .orEmpty()

        val body = when {
            bigText.isNotEmpty() -> bigText
            textLines.isNotEmpty() -> textLines
            else -> normalText
        }

        return ExtractedContent(
            title = title,
            text = body,
            subText = subText,
            conversationTitle = conversationTitle
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        fun requestRebindIfNeeded(context: Context) {
            try {
                requestRebind(ComponentName(context, ZaptNotificationListenerService::class.java))
            } catch (_: Exception) {
                // Ignore if permission not yet granted
            }
        }
    }
}
