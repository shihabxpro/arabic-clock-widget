package com.shihab.arabicclock.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.toArgb
import java.time.LocalDateTime
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws the analog widget face into a transparent bitmap. Glance cannot host a Canvas, so the
 * face is rasterised here and handed to the widget as an image.
 */
fun renderAnalogFace(
    scheme: ColorScheme,
    now: LocalDateTime,
    size: Int = 420,
): Bitmap {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val center = size / 2f
    val radius = size * 0.44f

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    // Outer ring
    paint.color = scheme.onSurface.toArgb()
    paint.alpha = 46
    paint.strokeWidth = size * 0.012f
    canvas.drawCircle(center, center, radius, paint)

    // Hour ticks
    paint.strokeWidth = size * 0.014f
    for (i in 0 until 12) {
        val angle = Math.toRadians((i * 30 - 90).toDouble())
        val major = i % 3 == 0
        paint.alpha = if (major) 190 else 96
        val inner = radius - if (major) size * 0.085f else size * 0.052f
        val outer = radius - size * 0.018f
        canvas.drawLine(
            center + (cos(angle) * inner).toFloat(),
            center + (sin(angle) * inner).toFloat(),
            center + (cos(angle) * outer).toFloat(),
            center + (sin(angle) * outer).toFloat(),
            paint,
        )
    }

    // Hands
    val minuteAngle = Math.toRadians((now.minute * 6 - 90).toDouble())
    val hourAngle = Math.toRadians(((now.hour % 12) * 30 + now.minute * 0.5 - 90).toDouble())

    paint.alpha = 255
    paint.color = scheme.onSurface.toArgb()
    paint.strokeWidth = size * 0.035f
    canvas.drawLine(
        center,
        center,
        center + (cos(hourAngle) * radius * 0.48f).toFloat(),
        center + (sin(hourAngle) * radius * 0.48f).toFloat(),
        paint,
    )

    paint.color = scheme.primary.toArgb()
    paint.strokeWidth = size * 0.022f
    canvas.drawLine(
        center,
        center,
        center + (cos(minuteAngle) * radius * 0.72f).toFloat(),
        center + (sin(minuteAngle) * radius * 0.72f).toFloat(),
        paint,
    )

    paint.style = Paint.Style.FILL
    paint.color = scheme.primary.toArgb()
    canvas.drawCircle(center, center, size * 0.026f, paint)

    paint.color = scheme.onSurface.toArgb()
    canvas.drawCircle(center, center, size * 0.011f, paint)

    return bitmap
}
