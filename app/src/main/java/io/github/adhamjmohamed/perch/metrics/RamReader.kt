package io.github.adhamjmohamed.perch.metrics

import android.app.ActivityManager

object RamReader {
    // Pure function: returns used percent (0..100) or null if total <= 0
    fun usedPercent(totalBytes: Long, availBytes: Long): Int? {
        if (totalBytes <= 0) return null
        val used = totalBytes - availBytes
        val pct = (used.toDouble() * 100.0) / totalBytes.toDouble()
        val percent = kotlin.math.floor(pct + 0.5).toInt()
        val clamped = when {
            percent < 0 -> 0
            percent > 100 -> 100
            else -> percent
        }
        return clamped
    }

    // Thin wrapper reading ActivityManager.MemoryInfo
    fun read(activityManager: ActivityManager): Int? {
        val mi = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(mi)
        return usedPercent(mi.totalMem, mi.availMem)
    }
}
