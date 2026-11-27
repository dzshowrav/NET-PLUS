package com.example.settings

enum class ThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class NotificationStyleMode(val label: String, val description: String) {
    BOTH("Both (Compact & Expanded)", "Minimal strip when collapsed, full metrics when expanded"),
    COMPACT("Compact Only", "Single-strip low-profile notification"),
    EXPANDED("Expanded Focus", "Full side-by-side download & upload telemetry")
}

enum class DisplayMetricsMode(val label: String) {
    DOWNLOAD_UPLOAD_COMBINED("Download + Upload + Combined"),
    DOWNLOAD_UPLOAD("Download + Upload"),
    DOWNLOAD_ONLY("Download Only"),
    UPLOAD_ONLY("Upload Only")
}

enum class SpeedUnit(val label: String, val shortLabel: String) {
    AUTO_BYTES("Auto (B/s, KB/s, MB/s)", "Auto"),
    KB_PER_SEC("Kilobytes / sec (KB/s)", "KB/s"),
    MB_PER_SEC("Megabytes / sec (MB/s)", "MB/s"),
    MBPS_BITS("Megabits / sec (Mbps)", "Mbps")
}

enum class LockscreenVisibility(val label: String) {
    PUBLIC("Show on Lockscreen"),
    PRIVATE("Hide Sensitive Speed on Lockscreen")
}

enum class SamplingInterval(val seconds: Int, val label: String) {
    ONE_SEC(1, "1 second (Live)"),
    TWO_SEC(2, "2 seconds (Balanced)"),
    THREE_SEC(3, "3 seconds (Saver)"),
    FIVE_SEC(5, "5 seconds (Ultra Saver)");

    val intervalMillis: Long get() = seconds * 1000L

    companion object {
        fun fromSeconds(seconds: Int): SamplingInterval =
            entries.firstOrNull { it.seconds == seconds } ?: ONE_SEC
    }
}

data class NetPulseSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val notificationStyle: NotificationStyleMode = NotificationStyleMode.BOTH,
    val displayMetrics: DisplayMetricsMode = DisplayMetricsMode.DOWNLOAD_UPLOAD_COMBINED,
    val speedUnit: SpeedUnit = SpeedUnit.AUTO_BYTES,
    val decimalPrecision: Int = 2,
    val showNetworkType: Boolean = true,
    val showConnectionStatus: Boolean = true,
    val showStatusBarSpeedIcon: Boolean = true,
    val lockscreenVisibility: LockscreenVisibility = LockscreenVisibility.PUBLIC,
    val samplingInterval: SamplingInterval = SamplingInterval.ONE_SEC,
    val lowPowerMode: Boolean = false,
    val autoStartOnBoot: Boolean = false,
    val wasExplicitlyStopped: Boolean = false
) {
    /** Effective refresh period in milliseconds, respecting low-power mode. */
    val effectiveIntervalMillis: Long
        get() = if (lowPowerMode) {
            maxOf(samplingInterval.intervalMillis, SamplingInterval.THREE_SEC.intervalMillis)
        } else {
            samplingInterval.intervalMillis
        }
}
