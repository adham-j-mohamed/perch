package io.github.adhamjmohamed.perch

import java.util.Locale

// New metrics holder per issue
data class Metrics(
    val cpuGhz: Double?,
    val cpuPercent: Int?,
    val gpuGhz: Double?,
    val gpuPercent: Int?,
    val ramPercent: Int?,
    val tempC: Int?,
    val refreshRateHz: Double?
)

object MetricsFormatter {
    private val US = Locale.US

    fun format(metrics: Metrics, cfg: OverlayConfig): List<String> {
        val parts = mutableListOf<String>()
        if (cfg.showCpu) {
            val cpuPart = buildCpuPart(metrics.cpuPercent, metrics.cpuGhz)
            cpuPart?.let { parts.add(it) }
        }
        if (cfg.showGpu) {
            val gpuPart = buildGpuPart(metrics.gpuPercent, metrics.gpuGhz)
            gpuPart?.let { parts.add(it) }
        }
        if (cfg.showRam) {
            metrics.ramPercent?.let { parts.add(String.format(US, "RAM %d%%", it)) }
        }
        if (cfg.showTemp) {
            metrics.tempC?.let { parts.add(String.format(US, "%d°C", it)) }
        }
        if (cfg.showRefreshRate) {
            metrics.refreshRateHz?.let {
                if (!it.isNaN()) {
                    val rounded = kotlin.math.round(it).toInt()
                    parts.add(String.format(US, "%dHz", rounded))
                }
            }
        }
        return parts
    }

    private fun buildCpuPart(percent: Int?, ghz: Double?): String? {
        if (percent == null && ghz == null) return null
        return when {
            percent != null && ghz != null -> String.format(US, "CPU %d%% %.1fGHz", percent, ghz)
            percent != null -> String.format(US, "CPU %d%%", percent)
            else -> String.format(US, "CPU %.1fGHz", ghz)
        }
    }

    private fun buildGpuPart(percent: Int?, ghz: Double?): String? {
        if (percent == null && ghz == null) return null
        return when {
            percent != null && ghz != null -> String.format(US, "GPU %d%% %.2fGHz", percent, ghz)
            percent != null -> String.format(US, "GPU %d%%", percent)
            else -> String.format(US, "GPU %.2fGHz", ghz)
        }
    }
}
