package io.github.adhamjmohamed.perch.power

import kotlin.math.round

object PowerSampleParser {
    data class SplitResult(val procStat: String, val cpuFreqBlock: String, val gpuBlock: String)

    fun split(output: String): SplitResult {
        val marker1 = "@@cpufreq"
        val marker2 = "@@gpu"
        val idx1 = output.indexOf(marker1)
        val idx2 = output.indexOf(marker2)
        if (idx1 == -1 || idx2 == -1 || idx2 < idx1) {
            // Fallback: everything before marker1 is procStat, rest empty
            val proc = if (idx1 == -1) output else output.substring(0, idx1)
            return SplitResult(proc, "", "")
        }
        val proc = output.substring(0, idx1)
        val cpuBlock = output.substring(idx1 + marker1.length, idx2)
        val gpuBlock = output.substring(idx2 + marker2.length)
        return SplitResult(proc, cpuBlock, gpuBlock)
    }

    /**
     * Parse cpu freq block which contains lines with scaling_cur_freq (kHz). Return highest in GHz with 1 decimal, or null.
     */
    fun parseCpuFreqBlock(block: String): Double? {
        val lines = block.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }
        val freqs = mutableListOf<Long>()
        for (l in lines) {
            val v = l.toLongOrNull() ?: continue
            freqs.add(v)
        }
        if (freqs.isEmpty()) return null
        val maxKHz = freqs.maxOrNull() ?: return null
        val ghz = maxKHz.toDouble() / 1_000_000.0
        return (round(ghz * 10) / 10.0)
    }
}
