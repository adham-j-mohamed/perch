package io.github.adhamjmohamed.perch.metrics

import java.util.Locale

object MetricsFormatter {
    fun format(cpuGhz: Double?, gpuGhz: Double?, ramPercent: Int?, tempC: Int?): String {
        val parts = mutableListOf<String>()
        cpuGhz?.let { parts += String.format(Locale.US, "CPU %.1fGHz", it) }
        gpuGhz?.let { parts += String.format(Locale.US, "GPU %.2fGHz", it) }
        ramPercent?.let { parts += String.format(Locale.US, "RAM %d%%", it) }
        tempC?.let { parts += String.format(Locale.US, "%d°C", it) }
        return parts.joinToString(" · ")
    }
}
