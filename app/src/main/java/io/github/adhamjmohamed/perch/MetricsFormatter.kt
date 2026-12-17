package io.github.adhamjmohamed.perch

// Simple metrics holder used by the formatter
data class Metrics(
    val cpuPercent: Double?,
    val gpuPercent: Double?,
    val ramBytes: Long?,
    val tempCelsius: Double?,
    val refreshRate: Double?
)

object MetricsFormatter {
    fun formatRefreshRate(rate: Double?): String? {
        if (rate == null || rate.isNaN()) return null
        val rounded = kotlin.math.round(rate).toInt()
        return "${rounded}Hz"
    }

    fun format(metrics: Metrics, cfg: OverlayConfig): List<String> {
        val parts = mutableListOf<String>()
        if (cfg.showCpu) {
            metrics.cpuPercent?.let { parts.add("CPU: ${formatPercent(it)}") }
        }
        if (cfg.showGpu) {
            metrics.gpuPercent?.let { parts.add("GPU: ${formatPercent(it)}") }
        }
        if (cfg.showRam) {
            metrics.ramBytes?.let { parts.add("RAM: ${formatBytes(it)}") }
        }
        if (cfg.showTemp) {
            metrics.tempCelsius?.let { parts.add("Temp: ${formatTemp(it)}") }
        }
        if (cfg.showRefreshRate) {
            formatRefreshRate(metrics.refreshRate)?.let { parts.add(it) }
        }
        return parts
    }

    private fun formatPercent(v: Double): String {
        val rounded = kotlin.math.round(v).toInt()
        return "${rounded}%"
    }

    private fun formatBytes(b: Long): String {
        // show in GB with one decimal if needed
        val gb = b.toDouble() / (1024.0 * 1024.0 * 1024.0)
        return if (gb >= 1.0) {
            String.format("%.1fGB", gb)
        } else {
            val mb = b.toDouble() / (1024.0 * 1024.0)
            String.format("%.1fMB", mb)
        }
    }

    private fun formatTemp(t: Double): String {
        val rounded = kotlin.math.round(t).toInt()
        return "${rounded}°C"
    }
}
