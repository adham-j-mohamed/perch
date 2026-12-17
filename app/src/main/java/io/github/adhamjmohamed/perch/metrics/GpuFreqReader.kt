package io.github.adhamjmohamed.perch.metrics

import java.io.File
import kotlin.math.round

class GpuFreqReader(private val candidatesProvider: () -> List<File> = {
    val sysGpuPath = "/sys/class/kgsl/kgsl-3d0"
    listOf(
        File(sysGpuPath, "gpuclk"),
        File(sysGpuPath, "devfreq/gpufreq/cur_freq"),
        File(sysGpuPath, "gpufreq")
    )
}) {
    /**
     * Tries a few common locations for GPU frequency files. Returns the first readable frequency in GHz with two decimals, or null.
     */
    fun read(): Double? {
        val candidates = candidatesProvider()
        for (f in candidates) {
            if (!f.exists() || !f.canRead()) continue
            try {
                val text = f.readText().trim()
                // Some files return Hz, others kHz
                val asLong = text.toLongOrNull() ?: continue
                val ghz = if (asLong > 1_000_000_000L) {
                    // value in Hz
                    asLong.toDouble() / 1_000_000_000.0
                } else if (asLong > 1_000_000L) {
                    // value in kHz
                    asLong.toDouble() / 1_000_000.0
                } else {
                    // fallback: assume kHz
                    asLong.toDouble() / 1_000_000.0
                }
                // round to 2 decimals
                val rounded = (round(ghz * 100) / 100.0)
                return rounded
            } catch (_: Exception) {
            }
        }
        return null
    }
}
