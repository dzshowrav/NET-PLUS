package com.example.monitoring

/**
 * Utility that derives real-time Download, Upload, and Combined throughput (in bytes/sec)
 * from cumulative device RX/TX byte counters and monotonic elapsed timestamps.
 *
 * Formulas:
 * - Download = (RX_current - RX_previous) / delta_t
 * - Upload   = (TX_current - TX_previous) / delta_t
 * - Combined = Download + Upload
 *
 * Handles:
 * - Actual monotonic elapsed time (never assumes a fixed 1-second interval)
 * - Independent RX and TX speed calculations & counter-reset protection
 * - Unsupported TrafficStats counters (-1)
 * - Idle states and disconnected networks
 * - Thread-safe resets during Wi-Fi / Mobile Data handovers
 */
class ThroughputCalculator {

    private val lock = Any()
    private var previousSample: TrafficSample? = null

    /**
     * Clears the stored baseline sample (e.g., on pause, stop, or network handover)
     * so the next sample establishes a fresh baseline without emitting stale spikes.
     */
    fun reset() {
        synchronized(lock) {
            previousSample = null
        }
    }

    /**
     * Updates the internal baseline with [sample] and returns the derived [SpeedReading].
     */
    fun calculate(sample: TrafficSample, isNetworkConnected: Boolean = true): SpeedReading {
        synchronized(lock) {
            if (!sample.isSupported) {
                previousSample = null
                return unavailableReading(sample.elapsedRealtimeMs)
            }

            val prev = previousSample
            if (prev == null) {
                previousSample = sample
                return zeroReading(sample.elapsedRealtimeMs)
            }

            val deltaTimeMs = sample.elapsedRealtimeMs - prev.elapsedRealtimeMs
            if (deltaTimeMs == 0L) {
                // Duplicate timestamp tick; preserve previous baseline to avoid dropping bytes
                return zeroReading(sample.elapsedRealtimeMs)
            }
            if (deltaTimeMs < 0L) {
                // Monotonic timestamp went backward; re-baseline cleanly
                previousSample = sample
                return zeroReading(sample.elapsedRealtimeMs)
            }

            previousSample = sample
            return computeBetween(
                previous = prev,
                current = sample,
                isNetworkConnected = isNetworkConnected
            )
        }
    }

    companion object {

        /**
         * Stateless helper deriving Download, Upload, and Combined speeds (bytes/sec)
         * directly from two byte-counter snapshots.
         */
        fun computeBetween(
            previous: TrafficSample,
            current: TrafficSample,
            isNetworkConnected: Boolean = true
        ): SpeedReading {
            if (!previous.isSupported || !current.isSupported) {
                return unavailableReading(current.elapsedRealtimeMs)
            }

            val deltaTimeMs = current.elapsedRealtimeMs - previous.elapsedRealtimeMs
            if (deltaTimeMs <= 0L || !isNetworkConnected) {
                return zeroReading(current.elapsedRealtimeMs)
            }

            val rawDeltaRx = current.rxBytes - previous.rxBytes
            val rawDeltaTx = current.txBytes - previous.txBytes

            // Handle counter resets independently per direction so negative deltas never leak
            val safeDeltaRx = if (rawDeltaRx > 0L) rawDeltaRx else 0L
            val safeDeltaTx = if (rawDeltaTx > 0L) rawDeltaTx else 0L

            val deltaTimeSeconds = deltaTimeMs / 1000.0
            val downloadBytesPerSec = safeDeltaRx / deltaTimeSeconds
            val uploadBytesPerSec = safeDeltaTx / deltaTimeSeconds
            val combinedBytesPerSec = downloadBytesPerSec + uploadBytesPerSec

            return SpeedReading(
                downloadBytesPerSec = downloadBytesPerSec,
                uploadBytesPerSec = uploadBytesPerSec,
                combinedBytesPerSec = combinedBytesPerSec,
                isMeasurementUnavailable = false,
                timestampElapsedMs = current.elapsedRealtimeMs
            )
        }

        private fun zeroReading(timestampElapsedMs: Long): SpeedReading = SpeedReading(
            downloadBytesPerSec = 0.0,
            uploadBytesPerSec = 0.0,
            combinedBytesPerSec = 0.0,
            isMeasurementUnavailable = false,
            timestampElapsedMs = timestampElapsedMs
        )

        private fun unavailableReading(timestampElapsedMs: Long): SpeedReading = SpeedReading(
            downloadBytesPerSec = 0.0,
            uploadBytesPerSec = 0.0,
            combinedBytesPerSec = 0.0,
            isMeasurementUnavailable = true,
            timestampElapsedMs = timestampElapsedMs
        )
    }
}
