package io.github.adhamjmohamed.perch.metrics

import java.io.File
import kotlin.math.round

class GpuFreqReader(private val sysGpuPath: String = "/sys/class/kgsl/kgsl-3d0") {
    /**
     * Tries a few common locations for GPU frequency files. Returns the first readable frequency in GHz with two decimals, or null.
     */
    fun read(): Double? {
        val candidates = listOf(
            File(sysGpuPath, "gpuclk"),
            File(sysGpuPath, "devfreq/gpufreq/cur_freq"),
            File(sysGpuPath, "gpufreq")
        )
        for (f in candidates) {
            if (!f.exists() || !f.canRead()) continue
            try {
                val text = f.readText().trim()
                val kHz = text.toLongOrNull() ?: continue
                val ghz = kHz.toDouble() / 1_000_000.0
                // round to 2 decimals
                val rounded = (round(ghz * 100) / 100.0)
                return rounded
            } catch (_: Exception) {
            }
        }
        return null
    }
}
