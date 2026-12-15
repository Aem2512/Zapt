package com.zapt.notiflogger

import android.content.Context
import android.content.SharedPreferences

/** Zapt's settings (one SharedPreferences file, like Trace and Cue). */
object Prefs {
    const val ENABLED = "enabled"
    const val SKIP_ONGOING = "skipOngoing"
    const val SKIP_DUPES = "skipDupes"
    const val LOCK = "appLock"
    const val RETENTION = "retentionDays"
    const val MUTED = "mutedApps"
    const val GUIDE_DONE = "guideDone"
    const val CODES = "highlightCodes"
    const val WORDS = "highlightWords"
    const val ICON = "appIcon"
    const val LOCK_AFTER = "lockAfter"

    private val DEFAULTS = mapOf(
        ENABLED to true,
        SKIP_ONGOING to true,
        SKIP_DUPES to true,
        LOCK to false,
        CODES to true,
    )

    /** Days to keep; 0 keeps everything. */
    val RETENTIONS = listOf(7, 30, 90, 365, 0)

    @JvmStatic
    fun sp(c: Context): SharedPreferences = c.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** Keys that are not settings: never backed up, imported or reset. */
    val NOT_SETTINGS = setOf("updLatest", "updNotes", "updUrl", "updChecked", "updNotified", "updAuto", "updTaps", ICON, GUIDE_DONE)

    /** Every setting back to its default (update info stays). */
    fun resetAll(c: Context) {
        val e = sp(c).edit()
        for (k in sp(c).all.keys) if (k !in NOT_SETTINGS) e.remove(k)
        e.apply()
    }

    fun on(c: Context, key: String) = sp(c).getBoolean(key, DEFAULTS[key] ?: false)
    fun set(c: Context, key: String, v: Boolean) = sp(c).edit().putBoolean(key, v).apply()

    fun retention(c: Context) = sp(c).getInt(RETENTION, 30)
    fun retention(c: Context, v: Int) = sp(c).edit().putInt(RETENTION, v).apply()

    fun muted(c: Context): Set<String> = sp(c).getStringSet(MUTED, null)?.toSet() ?: emptySet()
    fun mute(c: Context, pkg: String, on: Boolean) {
        val s = muted(c).toMutableSet()
        if (on) s += pkg else s -= pkg
        sp(c).edit().putStringSet(MUTED, s).apply()
    }

    /** Your own highlight words, as typed. */
    fun words(c: Context): List<String> = (sp(c).getStringSet(WORDS, null) ?: emptySet()).sortedBy { it.lowercase() }
    fun word(c: Context, w: String, on: Boolean) {
        val s = (sp(c).getStringSet(WORDS, null) ?: emptySet()).toMutableSet()
        if (on) s += w.trim() else s.removeAll { it.equals(w, true) }
        sp(c).edit().putStringSet(WORDS, s).apply()
    }

    fun icon(c: Context): String = sp(c).getString(ICON, "z1") ?: "z1"
    fun icon(c: Context, v: String) = sp(c).edit().putString(ICON, v).apply()

    /** Seconds away before App Lock asks again; 0 is every time you leave Zapt. */
    val LOCK_AFTERS = listOf(0, 60, 120, 300, 600)
    fun lockAfter(c: Context) = sp(c).getInt(LOCK_AFTER, 0)
    fun lockAfter(c: Context, v: Int) = sp(c).edit().putInt(LOCK_AFTER, v).apply()
    fun lockAfterName(s: Int) = when (s) {
        0 -> "Every Close"
        60 -> "After 1 Minute"
        else -> "After ${s / 60} Minutes"
    }

    fun retentionName(days: Int) = when (days) {
        0 -> "Forever"
        7 -> "1 Week"
        30 -> "1 Month"
        90 -> "3 Months"
        365 -> "1 Year"
        else -> "$days Days"
    }
}
