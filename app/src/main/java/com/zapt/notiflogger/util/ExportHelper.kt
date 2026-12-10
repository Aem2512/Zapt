package com.zapt.notiflogger.util

import android.content.Context
import android.net.Uri
import com.google.gson.GsonBuilder
import com.zapt.notiflogger.data.NotificationEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ExportHelper {
    private val gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun writeJsonToUri(
        context: Context,
        uri: Uri,
        items: List<NotificationEntity>
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val json = gson.toJson(items)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open output stream")
            items.size
        }
    }
}
