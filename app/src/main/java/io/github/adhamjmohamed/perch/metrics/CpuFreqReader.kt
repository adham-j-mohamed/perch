package io.github.adhamjmohamed.perch.metrics

import java.io.File
import kotlin.math.round

class CpuFreqReader(private val sysCpuPath: String = "/sys/devices/system/cpu") {
    /**
     * Reads scaling_cur_freq from cpu* /cpufreq/scaling_cur_freq files (kHz).
     * Skips missing or unreadable files. Returns highest core frequency in GHz with one decimal, or null.
     */
    fun read(): Double? {
        val cpuDir = File(sysCpuPath)
        if (!cpuDir.exists() || !cpuDir.isDirectory) return null
        val freqs = mutableListOf<Long>()
        cpuDir.listFiles()?.forEach { cpu ->
            if (!cpu.isDirectory) return@forEach
            if (!cpu.name.startsWith("cpu")) return@forEach
            val freqFile = File(cpu, "cpufreq/scaling_cur_freq")
            if (!freqFile.exists() || !freqFile.canRead()) return@forEach
            try {
                val text = freqFile.readText().trim()
                val kHz = text.toLongOrNull() ?: return@forEach
                freqs += kHz
            } catch (_: Exception) {
            }
        }
        if (freqs.isEmpty()) return null
        val maxKHz = freqs.maxOrNull() ?: return null
        val ghz = maxKHz.toDouble() / 1_000_000.0 // kHz -> GHz
        // round to 1 decimal
        val rounded = (round(ghz * 10) / 10.0)
        return rounded
    }
}
