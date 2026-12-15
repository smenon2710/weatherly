package com.example.weatherly.notifications

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.widget.ImageView
import android.widget.ScrollView
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.weatherly.R
import com.example.weatherly.util.wmoText
import java.io.File

/**
 * Debug-only check of the status notification's condition icon ([WeatherNotifier.conditionIcon])
 * for every condition, day and night.
 *
 * On launch it draws a sheet of every icon on a light and a dark notification-coloured card,
 * shows it, and saves it to `<external files>/notification_qa/icons.png`. With `--ez post true`
 * it also posts one test notification per condition (ids from [BASE_ID]); `--ez clear true`
 * removes them.
 *
 * adb shell am start -n io.github.smenon2710.skyspeak.debug/com.example.weatherly.notifications.NotificationQaActivity --ez post true
 */
class NotificationQaActivity : Activity() {

    private data class Case(val code: Int, val isDay: Boolean)

    private val cases = listOf(0, 1, 2, 3, 45, 48, 51, 53, 55, 56, 61, 63, 65, 66, 67, 71, 73, 75, 77, 80, 81, 82, 85, 86, 95, 96, 99)
        .map { Case(it, true) } +
        listOf(0, 2, 3, 45, 51, 61, 65, 71, 75, 82, 95, 99).map { Case(it, false) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val manager = NotificationManagerCompat.from(this)
        if (intent.getBooleanExtra("clear", false)) cases.indices.forEach { manager.cancel(BASE_ID + it) }
        if (intent.getBooleanExtra("post", false)) post()

        val sheet = drawSheet()
        // Off the main thread: lint's ThreadConstraint check fails the build on main-thread file I/O.
        Thread {
            File(getExternalFilesDir("notification_qa"), "icons.png").outputStream().use {
                sheet.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }.start()
        setContentView(ScrollView(this).apply {
            addView(ImageView(this@NotificationQaActivity).apply {
                setImageBitmap(sheet); adjustViewBounds = true
            })
        })
    }

    private fun label(c: Case) = "${c.code} ${wmoText(c.code)}${if (c.isDay) "" else " (night)"}"

    @SuppressLint("MissingPermission")
    private fun post() {
        WeatherNotificationChannels.ensureCreated(this)
        val manager = NotificationManagerCompat.from(this)
        cases.forEachIndexed { i, c ->
            manager.notify(
                BASE_ID + i,
                NotificationCompat.Builder(this, WeatherNotificationChannels.WEATHER_STATUS)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("QA · ${label(c)}")
                    .setContentText("Test notification — remove with --ez clear true")
                    .setLargeIcon(WeatherNotifier.conditionIcon(this, c.code, c.isDay))
                    .setGroup("notification_qa")
                    .build()
            )
        }
    }

    /** Each row: the label, then the icon on a light card and on a dark card (Pixel shade tones). */
    private fun drawSheet(): Bitmap {
        val icon = resources.getDimensionPixelSize(android.R.dimen.notification_large_icon_width)
        val pad = icon / 4
        val labelW = icon * 4
        val rowH = icon + pad * 2
        val width = labelW + (icon + pad * 2) * 2
        val bmp = Bitmap.createBitmap(width, rowH * cases.size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = icon * 0.28f }
        val light = Paint().apply { color = LIGHT_CARD }
        val dark = Paint().apply { color = DARK_CARD }
        cases.forEachIndexed { i, c ->
            val top = (i * rowH).toFloat()
            canvas.drawText(label(c), pad.toFloat(), top + rowH / 2f + text.textSize / 3, text)
            listOf(light, dark).forEachIndexed { j, bg ->
                val bitmap = WeatherNotifier.conditionIcon(this, c.code, c.isDay, darkShade = j == 1)
                val left = labelW + j * (icon + pad * 2).toFloat()
                canvas.drawRect(RectF(left, top, left + icon + pad * 2, top + rowH), bg)
                canvas.drawBitmap(bitmap, left + pad, top + pad, null)
            }
        }
        return bmp
    }

    private companion object {
        const val BASE_ID = 905000
        // Close to the Pixel's notification card colours in light and dark theme.
        val LIGHT_CARD = Color.parseColor("#F1F3F8")
        val DARK_CARD = Color.parseColor("#1F2125")
    }
}
