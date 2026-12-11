package com.zapt.notiflogger

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.core.graphics.drawable.toBitmap
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/** Sender photos and notification pictures: saved once each (named by content), shown, saved to the gallery. */
object Pics {
    /** Saves a picture into the log's folder. Returns its file name, or "" when there is nothing to save. */
    fun keep(c: Context, b: Bitmap?, prefix: String, maxSide: Int): String {
        if (b == null || b.width < 8 || b.height < 8) return ""
        return try {
            val s = minOf(1f, maxSide.toFloat() / maxOf(b.width, b.height))
            val bmp = if (s < 1f) Bitmap.createScaledBitmap(b, (b.width * s).toInt(), (b.height * s).toInt(), true) else b
            val bytes = ByteArrayOutputStream().use {
                if (bmp.hasAlpha()) bmp.compress(Bitmap.CompressFormat.PNG, 100, it) else bmp.compress(Bitmap.CompressFormat.JPEG, 94, it)
                it.toByteArray()
            }
            val md = MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { "%02x".format(it) }
            val name = prefix + md + if (bmp.hasAlpha()) ".png" else ".jpg"
            val f = File(Store.pics(c), name)
            if (!f.exists()) f.writeBytes(bytes) else f.setLastModified(System.currentTimeMillis())
            name
        } catch (_: Throwable) {
            ""
        }
    }

    fun keep(c: Context, d: Drawable?, prefix: String, maxSide: Int): String {
        if (d == null) return ""
        return try {
            val w = d.intrinsicWidth.takeIf { it > 0 } ?: 256
            val h = d.intrinsicHeight.takeIf { it > 0 } ?: 256
            keep(c, d.toBitmap(w, h), prefix, maxSide)
        } catch (_: Throwable) {
            ""
        }
    }

    fun file(c: Context, name: String): File? = if (name.isEmpty()) null else File(Store.pics(c), name).takeIf { it.exists() }

    private val thumbs = ConcurrentHashMap<String, Bitmap>()

    /** A small copy for the log rows, decoded once. */
    fun thumb(c: Context, name: String, side: Int): Bitmap? {
        if (name.isEmpty()) return null
        thumbs["$name@$side"]?.let { return it }
        val f = file(c, name) ?: return null
        return try {
            val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(f.path, o)
            var sample = 1
            while (maxOf(o.outWidth, o.outHeight) / (sample * 2) >= side) sample *= 2
            BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = sample })
                ?.also { if (thumbs.size > 300) thumbs.clear(); thumbs["$name@$side"] = it }
        } catch (_: Throwable) {
            null
        }
    }

    /** The full picture, for the viewer. */
    fun full(c: Context, name: String): Bitmap? = file(c, name)?.let { BitmapFactory.decodeFile(it.path) }

    /** Copies it into Pictures/Zapt, so the gallery shows it. */
    fun toGallery(c: Context, name: String): Boolean {
        val f = file(c, name) ?: return false
        return try {
            val png = name.endsWith(".png")
            val v = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "Zapt_" + System.currentTimeMillis() + if (png) ".png" else ".jpg")
                put(MediaStore.Images.Media.MIME_TYPE, if (png) "image/png" else "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Zapt")
            }
            val uri = c.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v) ?: return false
            c.contentResolver.openOutputStream(uri)?.use { out -> f.inputStream().use { it.copyTo(out) } } != null
        } catch (_: Throwable) {
            false
        }
    }

    /** Writes it to a file you picked (Files, Drive...). */
    fun toFile(c: Context, name: String, uri: Uri): Boolean {
        val f = file(c, name) ?: return false
        return try {
            c.contentResolver.openOutputStream(uri, "w")?.use { out -> f.inputStream().use { it.copyTo(out) } } != null
        } catch (_: Throwable) {
            false
        }
    }
}
