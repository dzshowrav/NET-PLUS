package com.netpulse.utils

import com.example.settings.SpeedUnit
import java.util.Locale

/**
 * Structured representation of a formatted network speed reading, separated into numeric [value]
 * and [unit] so compact notifications, expanded tiles, and status-bar icons can style them cleanly.
 */
data class FormattedSpeed(
    val value: String,
    val unit: String
) {
    val fullText: String get() = "$value $unit"
}

/**
 * Handles automatic unit conversion (B/s, KB/s, MB/s, GB/s, Mbps) and number formatting
 * for real-time speed metrics displayed in NetPulse notifications and UI previews.
 */
object SpeedFormatter {

    private const val KILOBYTE = 1024.0
    private const val MEGABYTE = 1024.0 * 1024.0
    private const val GIGABYTE = 1024.0 * 1024.0 * 1024.0
    private const val BITS_PER_BYTE = 8.0
    private const val MEGABIT_BITS = 1_000_000.0
    private const val KILOBIT_BITS = 1_000.0
    private const val GIGABIT_BITS = 1_000_000_000.0

    /**
     * Formats [bytesPerSec] according to the user's preferred [unit] and decimal [precision] (0..2).
     * Negative, NaN, and infinite inputs are safely sanitized to 0.
     */
    fun format(
        bytesPerSec: Double,
        unit: SpeedUnit = SpeedUnit.AUTO_BYTES,
        precision: Int = 2
    ): FormattedSpeed {
        val safeBytes = sanitize(bytesPerSec)
        val clampedPrecision = precision.coerceIn(0, 2)

        return when (unit) {
            SpeedUnit.AUTO_BYTES -> formatAutoBytes(safeBytes, clampedPrecision)
            SpeedUnit.KB_PER_SEC -> FormattedSpeed(
                value = formatNumber(safeBytes / KILOBYTE, clampedPrecision),
                unit = "KB/s"
            )
            SpeedUnit.MB_PER_SEC -> FormattedSpeed(
                value = formatNumber(safeBytes / MEGABYTE, clampedPrecision),
                unit = "MB/s"
            )
            SpeedUnit.MBPS_BITS -> FormattedSpeed(
                value = formatNumber((safeBytes * BITS_PER_BYTE) / MEGABIT_BITS, clampedPrecision),
                unit = "Mbps"
            )
        }
    }

    /**
     * Convenience helper returning the combined value + unit string (e.g. "2.45 MB/s").
     */
    fun formatText(
        bytesPerSec: Double,
        unit: SpeedUnit = SpeedUnit.AUTO_BYTES,
        precision: Int = 2
    ): String = format(bytesPerSec, unit, precision).fullText

    /**
     * Formats [bytesPerSec] using automatic bit-based units (bps, Kbps, Mbps, Gbps).
     */
    fun formatAutoBits(
        bytesPerSec: Double,
        precision: Int = 2
    ): FormattedSpeed {
        val bitsPerSec = sanitize(bytesPerSec) * BITS_PER_BYTE
        val clampedPrecision = precision.coerceIn(0, 2)
        return when {
            bitsPerSec >= GIGABIT_BITS -> FormattedSpeed(
                formatNumber(bitsPerSec / GIGABIT_BITS, clampedPrecision),
                "Gbps"
            )
            bitsPerSec >= MEGABIT_BITS -> FormattedSpeed(
                formatNumber(bitsPerSec / MEGABIT_BITS, clampedPrecision),
                "Mbps"
            )
            bitsPerSec >= KILOBIT_BITS -> FormattedSpeed(
                formatNumber(bitsPerSec / KILOBIT_BITS, clampedPrecision),
                "Kbps"
            )
            else -> FormattedSpeed(
                String.format(Locale.US, "%.0f", bitsPerSec),
                "bps"
            )
        }
    }

    /**
     * Compact 2-line speed values tailored for the Android status bar 24dp small icon bitmap.
     * Limits digit width so text stays sharp and legible without clipping.
     */
    fun formatForStatusBar(
        bytesPerSec: Double,
        unit: SpeedUnit = SpeedUnit.AUTO_BYTES
    ): FormattedSpeed {
        val safeBytes = sanitize(bytesPerSec)

        if (unit == SpeedUnit.MBPS_BITS) {
            val mbps = (safeBytes * BITS_PER_BYTE) / MEGABIT_BITS
            return FormattedSpeed(compactDigits(mbps), "Mb/s")
        }

        return when {
            safeBytes >= GIGABYTE -> FormattedSpeed(compactDigits(safeBytes / GIGABYTE), "GB/s")
            safeBytes >= MEGABYTE -> FormattedSpeed(compactDigits(safeBytes / MEGABYTE), "MB/s")
            safeBytes >= KILOBYTE -> FormattedSpeed(compactDigits(safeBytes / KILOBYTE), "KB/s")
            else -> FormattedSpeed(String.format(Locale.US, "%.0f", safeBytes), "B/s")
        }
    }

    private fun formatAutoBytes(bytesPerSec: Double, precision: Int): FormattedSpeed {
        return when {
            bytesPerSec >= GIGABYTE -> FormattedSpeed(
                formatNumber(bytesPerSec / GIGABYTE, precision),
                "GB/s"
            )
            bytesPerSec >= MEGABYTE -> FormattedSpeed(
                formatNumber(bytesPerSec / MEGABYTE, precision),
                "MB/s"
            )
            bytesPerSec >= KILOBYTE -> FormattedSpeed(
                formatNumber(bytesPerSec / KILOBYTE, precision),
                "KB/s"
            )
            else -> FormattedSpeed(
                String.format(Locale.US, "%.0f", bytesPerSec),
                "B/s"
            )
        }
    }

    private fun sanitize(bytesPerSec: Double): Double {
        return if (bytesPerSec.isNaN() || bytesPerSec.isInfinite() || bytesPerSec < 0.0) {
            0.0
        } else {
            bytesPerSec
        }
    }

    private fun compactDigits(value: Double): String = when {
        value == 0.0 -> "0"
        value >= 100.0 -> String.format(Locale.US, "%.0f", value)
        else -> String.format(Locale.US, "%.1f", value)
    }

    private fun formatNumber(value: Double, precision: Int): String {
        return String.format(Locale.US, "%.${precision}f", value)
    }
}
