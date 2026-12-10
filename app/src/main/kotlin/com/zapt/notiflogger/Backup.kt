package com.zapt.notiflogger

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

/** Backs up and imports every Zapt setting as a small JSON file you pick (the log itself is not included). */
object Backup {
    fun write(c: Context, uri: Uri): Boolean = try {
        val prefs = JSONObject()
        for ((k, v) in Prefs.sp(c).all) {
            if (k in Prefs.NOT_SETTINGS) continue
            val o = JSONObject()
            when (v) {
                is Boolean -> o.put("b", v)
                is Int -> o.put("i", v)
                is Float -> o.put("f", v.toDouble())
                is String -> o.put("s", v)
                is Set<*> -> o.put("a", JSONArray(v.map { it.toString() }))
                else -> continue
            }
            prefs.put(k, o)
        }
        val root = JSONObject().put("app", "zapt").put("version", 1).put("prefs", prefs)
        c.contentResolver.openOutputStream(uri, "wt")?.use { it.write(root.toString(2).toByteArray()) } != null
    } catch (_: Throwable) {
        false
    }

    fun read(c: Context, uri: Uri): Boolean = try {
        val buf = ByteArrayOutputStream()
        val ok = c.contentResolver.openInputStream(uri)?.use { input ->
            val b = ByteArray(8192)
            while (true) {
                val n = input.read(b)
                if (n <= 0) break
                buf.write(b, 0, n)
                if (buf.size() > 256 * 1024) return false
            }
            true
        } ?: false
        if (!ok) return false
        val root = JSONObject(buf.toString("UTF-8"))
        if (root.optString("app") != "zapt") return false
        val prefs = root.getJSONObject("prefs")
        val e = Prefs.sp(c).edit()
        for (k in prefs.keys()) {
            if (k in Prefs.NOT_SETTINGS) continue
            val o = prefs.getJSONObject(k)
            when {
                o.has("b") -> e.putBoolean(k, o.getBoolean("b"))
                o.has("i") -> e.putInt(k, o.getInt("i"))
                o.has("f") -> e.putFloat(k, o.getDouble("f").toFloat())
                o.has("s") -> e.putString(k, o.getString("s"))
                o.has("a") -> {
                    val a = o.getJSONArray("a")
                    e.putStringSet(k, (0 until a.length()).map { a.getString(it) }.toSet())
                }
            }
        }
        e.apply()
        true
    } catch (_: Throwable) {
        false
    }
}
