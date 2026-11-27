package com.example.notification

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.graphics.drawable.IconCompat
import com.netpulse.utils.FormattedSpeed

/**
 * Generates a crisp monochrome two-line speed bitmap for the Android status bar small icon.
 * Caches the latest icon by rendered text key to avoid redundant Bitmap allocations while idle.
 */
class StatusBarSpeedIconGenerator {

    private var cachedKey: String? = null
    private var cachedIcon: IconCompat? = null

    fun createSpeedIcon(formatted: FormattedSpeed): IconCompat {
        val key = "${formatted.value}|${formatted.unit}"
        val existing = cachedIcon
        if (key == cachedKey && existing != null) {
            return existing
        }

        val size = 96
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = when {
                formatted.value.length >= 4 -> 42f
                formatted.value.length == 3 -> 48f
                else -> 54f
            }
        }

        val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 28f
        }

        val centerX = size / 2f
        canvas.drawText(formatted.value, centerX, 50f, valuePaint)
        canvas.drawText(formatted.unit, centerX, 86f, unitPaint)

        val icon = IconCompat.createWithBitmap(bitmap)
        cachedKey = key
        cachedIcon = icon
        return icon
    }

    fun clearCache() {
        cachedKey = null
        cachedIcon = null
    }
}
