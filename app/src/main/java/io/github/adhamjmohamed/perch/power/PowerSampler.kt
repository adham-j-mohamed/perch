package io.github.adhamjmohamed.perch.power

import io.github.adhamjmohamed.perch.metrics.CpuFreqReader
import io.github.adhamjmohamed.perch.metrics.GpuFreqReader

/**
 * PowerSampler runs a single shell command to fetch /proc/stat, cpu freq files and gpu util file.
 * It keeps a cached GPU path and previous proc stat to compute CPU percent between samples.
 */
class PowerSampler(private val shell: Shell) {
    private var gpuPath: String? = null
    private var prevProcStat: String? = null

    data class Sample(val cpuPercent: Int?, val cpuGhzFallback: Double?, val gpuPercent: Int?, val gpuGhzFallback: Double?)

    private suspend fun detectGpuPath(): String? {
        try {
            val out = shell.exec("for p in /sys/kernel/ged/hal/gpu_utilization /sys/class/kgsl/kgsl-3d0/gpu_busy_percentage; do [ -r \$p ] && echo \$p && break; done")
            val p = out.trim()
            return if (p.isEmpty()) null else p
        } catch (_: Exception) {
            return null
        }
    }

    suspend fun sample(): Sample {
        // Ensure gpuPath detected once
        if (gpuPath == null) {
            gpuPath = detectGpuPath()
        }

        // Build command
        val gpuCat = if (gpuPath != null) "cat $gpuPath 2>/dev/null" else ""
        val cmd = "head -1 /proc/stat; echo @@cpufreq; cat /sys/devices/system/cpu/cpu*/cpufreq/scaling_cur_freq 2>/dev/null; echo @@gpu; $gpuCat"
        val out = try {
            shell.exec(cmd)
        } catch (e: Exception) {
            // On error, fall back to GHz-only values
            val cpuGhz = try { CpuFreqReader().read() } catch (_: Exception) { null }
            val gpuGhz = try { GpuFreqReader().read() } catch (_: Exception) { null }
            return Sample(cpuPercent = null, cpuGhzFallback = cpuGhz, gpuPercent = null, gpuGhzFallback = gpuGhz)
        }

        val split = PowerSampleParser.split(out)
        val cpuPercent = ProcStatParser.computePercent(prevProcStat, split.procStat)
        prevProcStat = split.procStat

        val cpuGhzFromBlock = PowerSampleParser.parseCpuFreqBlock(split.cpuFreqBlock)
        val gpuPercent = GpuUtilParser.parse(split.gpuBlock)

        // If cpuGhzFromBlock is null, fall back to CpuFreqReader
        val cpuGhz = cpuGhzFromBlock ?: try { CpuFreqReader().read() } catch (_: Exception) { null }
        // gpuGhz fallback to reader when no gpu path or parse failed
        val gpuGhz = if (gpuPath == null) try { GpuFreqReader().read() } catch (_: Exception) { null } else null

        return Sample(cpuPercent = cpuPercent, cpuGhzFallback = cpuGhz, gpuPercent = gpuPercent, gpuGhzFallback = gpuGhz)
    }
}
