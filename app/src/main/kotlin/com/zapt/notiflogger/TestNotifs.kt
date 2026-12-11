package com.zapt.notiflogger

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.graphics.drawable.IconCompat

/**
 * Settings › Send Test Notifications: a burst of made-up notifications, so you can check that
 * Zapt logs them: chat messages with photos, a delivery code, a long text, a picture, links and a
 * message that is deleted a few seconds later. They come from Zapt itself.
 */
object TestNotifs {
    const val CHANNEL = "zapt_test"

    private fun avatar(letter: String, a: Int, b: Int): Bitmap {
        val s = 256
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, s.toFloat(), s.toFloat(), a, b, Shader.TileMode.CLAMP)
        cv.drawRect(0f, 0f, s.toFloat(), s.toFloat(), p)
        p.shader = null
        p.color = 0xFFFFFFFF.toInt()
        p.textSize = 120f
        p.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        p.textAlign = Paint.Align.CENTER
        cv.drawText(letter, s / 2f, s / 2f + 42f, p)
        return bmp
    }

    /** A made-up photo: a dusk sky with a glowing sun over two hills. */
    private fun picture(): Bitmap {
        val w = 1600
        val h = 1000
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), 0xFF2A1B5E.toInt(), 0xFFFF8A5B.toInt(), Shader.TileMode.CLAMP)
        cv.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        p.shader = RadialGradient(w * 0.68f, h * 0.55f, 260f, 0xFFFFE3A3.toInt(), 0x00FFE3A3, Shader.TileMode.CLAMP)
        cv.drawCircle(w * 0.68f, h * 0.55f, 260f, p)
        p.shader = null
        p.color = 0xFF1B1238.toInt()
        cv.drawOval(-300f, h * 0.68f, w * 0.75f, h * 1.6f, p)
        p.color = 0xFF120C26.toInt()
        cv.drawOval(w * 0.35f, h * 0.76f, w * 1.4f, h * 1.7f, p)
        return bmp
    }

    fun send(c: Context) {
        val nm = c.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Test notifications", NotificationManager.IMPORTANCE_DEFAULT))
        val me = Person.Builder().setName("You").build()
        val zehra = Person.Builder().setName("Zehra").setIcon(IconCompat.createWithBitmap(avatar("Z", 0xFFFF7A9C.toInt(), 0xFF8B5CF6.toInt()))).build()
        val ahmet = Person.Builder().setName("Ahmet").setIcon(IconCompat.createWithBitmap(avatar("A", 0xFF3EF0D2.toInt(), 0xFF1F6BFF.toInt()))).build()
        val base = System.currentTimeMillis()

        fun b() = NotificationCompat.Builder(c, CHANNEL).setSmallIcon(R.drawable.ic_zapt_tile).setAutoCancel(true)
        fun chat(id: Int, who: Person, text: String, t: Long, group: String? = null) =
            nm.notify(
                id,
                b().setStyle(
                    NotificationCompat.MessagingStyle(me).setConversationTitle(group).setGroupConversation(group != null)
                        .addMessage(text, t, who),
                ).build(),
            )

        val steps = listOf<() -> Unit>(
            { chat(9001, zehra, "Akşam 8'de buluşuyor muyuz? 🍕", base) },
            {
                nm.notify(
                    9002,
                    b().setContentTitle("Kolay Gelsin").setContentText("Kolay Gelsin Teslimat Kodu : [48213]  B016").build(),
                )
            },
            {
                val long = "Your weekly summary is ready. This week you walked 52,340 steps, slept an average of 7 hours " +
                    "and 12 minutes, and spent 3 hours less on your phone than last week. Your longest streak of focus " +
                    "was on Thursday, from 9:10 to 11:45. Tap to see every day, compare with last month, and set a new " +
                    "goal for next week. This is a long test notification, so you can check that Zapt keeps the whole text."
                nm.notify(9003, b().setContentTitle("Weekly Summary").setContentText(long).setStyle(NotificationCompat.BigTextStyle().bigText(long)).build())
            },
            { nm.notify(9004, b().setContentTitle("Google").setContentText("G-583920 is your Google verification code.").build()) },
            {
                val pic = picture()
                nm.notify(
                    9005,
                    b().setContentTitle("Ahmet sent a photo").setContentText("Look at this sunset")
                        .setLargeIcon(avatar("A", 0xFF3EF0D2.toInt(), 0xFF1F6BFF.toInt()))
                        .setStyle(NotificationCompat.BigPictureStyle().bigPicture(pic)).build(),
                )
            },
            {
                val text = "1234567890 takip numaralı kargonuz yola çıktı. Siparişiniz SA5392400. Canlı takip: https://example.com/t/1234567890"
                nm.notify(9006, b().setContentTitle("Kargo").setContentText(text).setStyle(NotificationCompat.BigTextStyle().bigText(text)).build())
            },
            { chat(9007, ahmet, "Şifreyi yanlışlıkla buraya yazdım: 7391", base + 1, "Ev") },
            // The same message (same sender and time) now says it was deleted: Zapt keeps the original.
            { chat(9007, ahmet, "This message was deleted", base + 1, "Ev") },
        )
        val h = Handler(Looper.getMainLooper())
        steps.forEachIndexed { i, step ->
            h.postDelayed({ try { step() } catch (_: Throwable) {} }, 400L + i * 900L + if (i == steps.lastIndex) 2500L else 0L)
        }
    }
}
