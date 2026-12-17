package io.github.adhamjmohamed.perch.metrics

import java.io.File
import kotlin.math.round

class GpuFreqReader(private val pathResolver: () -> List<File> = defaultPaths()) {
    companion object {
        private fun defaultPaths(): () -> List<File> = {
            listOf(
                // /sys/class/devfreq/*mali*/cur_freq (Hz)
                File("/sys/class/devfreq").listFiles()?.flatMap { dir ->
                    dir.listFiles()?.filter { it.name.contains("mali", ignoreCase = true) }?.map { File(it, "cur_freq") } ?: emptyList()
                } ?: emptyList(),
                // /sys/kernel/ged/hal/current_freqency (kHz)
                listOf(File("/sys/kernel/ged/hal/current_freqency")),
                // /sys/class/kgsl/kgsl-3d0/gpuclk (Hz)
                listOf(File("/sys/class/kgsl/kgsl-3d0/gpuclk"))
            ).flatten()
        }
    }

    /**
     * Tries known GPU freq paths in order. Returns GHz (Double) or null if none readable.
     */
    fun read(): Double? {
        val files = pathResolver()
        for (f in files) {
            if (f.exists() && f.canRead()) {
                try {
                    val text = f.readText().trim()
                    if (text.isEmpty()) continue
                    val value = text.toLongOrNull() ?: continue
                    return when (f.name.lowercase()) {
                        "cur_freq", "gpuclk" -> {
                            // likely in Hz
                            val ghz = value.toDouble() / 1_000_000_000.0
                            // round to 2 decimals
                            (round(ghz * 100) / 100.0)
                        }
                        "current_freqency" -> {
                            // spelled 'current_freqency' and is kHz according to spec
                            val ghz = value.toDouble() / 1_000_000.0
                            (round(ghz * 100) / 100.0)
                        }
                        else -> {
                            // fallback: if value > 1e6 assume Hz, else kHz
                            if (value > 1_000_000) {
                                val ghz = value.toDouble() / 1_000_000_000.0
                                (round(ghz * 100) / 100.0)
                            } else {
                                val ghz = value.toDouble() / 1_000_000.0
                                (round(ghz * 100) / 100.0)
                            }
                        }
                    }
                } catch (_: Exception) {
                }
            }
        }
        return null
    }
}
