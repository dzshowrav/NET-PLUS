package com.example.monitoring

import android.net.TrafficStats
import android.os.SystemClock

data class TrafficSample(
    val rxBytes: Long,
    val txBytes: Long,
    val elapsedRealtimeMs: Long
) {
    val isSupported: Boolean
        get() = rxBytes != TrafficStats.UNSUPPORTED.toLong() &&
            txBytes != TrafficStats.UNSUPPORTED.toLong() &&
            rxBytes >= 0L &&
            txBytes >= 0L
}

interface TrafficStatsCollector {
    fun sample(): TrafficSample
}

class AndroidTrafficStatsCollector : TrafficStatsCollector {
    override fun sample(): TrafficSample {
        val rx = TrafficStats.getTotalRxBytes()
        val tx = TrafficStats.getTotalTxBytes()
        val now = SystemClock.elapsedRealtime()
        return TrafficSample(
            rxBytes = rx,
            txBytes = tx,
            elapsedRealtimeMs = now
        )
    }
}
