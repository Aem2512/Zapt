package com.zapt.notiflogger.util

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import java.util.concurrent.ConcurrentHashMap

object AppInfoCache {
    private val nameCache = ConcurrentHashMap<String, String>()
    private val iconCache = ConcurrentHashMap<String, Drawable>()

    fun getAppName(context: Context, packageName: String): String {
        nameCache[packageName]?.let { return it }
        val resolved = try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(appInfo).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName
        }
        nameCache[packageName] = resolved
        return resolved
    }

    fun getAppIcon(context: Context, packageName: String): Drawable? {
        iconCache[packageName]?.let { return it }
        val icon = try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
        if (icon != null) {
            iconCache[packageName] = icon
        }
        return icon
    }
}
