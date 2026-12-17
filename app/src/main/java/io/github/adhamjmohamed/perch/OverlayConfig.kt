package io.github.adhamjmohamed.perch

data class OverlayConfig(
    val showCpu: Boolean,
    val showGpu: Boolean,
    val showRam: Boolean,
    val showTemp: Boolean,
    val showRefreshRate: Boolean,
    val position: Position,
    val intervalS: Int,
    val startOnBoot: Boolean
) {
    enum class Position { START, CENTER, END }

    companion object {
        // Defaults
        private const val DEFAULT_SHOW_CPU = true
        private const val DEFAULT_SHOW_GPU = true
        private const val DEFAULT_SHOW_RAM = true
        private const val DEFAULT_SHOW_TEMP = true
        private const val DEFAULT_SHOW_REFRESH_RATE = false
        private val DEFAULT_POSITION = Position.END
        private const val DEFAULT_INTERVAL_S = 1
        private const val DEFAULT_START_ON_BOOT = false

        fun fromPrefs(map: Map<String, Any?>): OverlayConfig {
            fun anyToBoolean(key: String, default: Boolean): Boolean {
                val v = map[key]
                return when (v) {
                    is Boolean -> v
                    is String -> {
                        when (v.lowercase()) {
                            "true" -> true
                            "false" -> false
                            else -> default
                        }
                    }
                    is Number -> v.toInt() != 0
                    else -> default
                }
            }

            val showCpu = anyToBoolean("show_cpu", DEFAULT_SHOW_CPU)
            val showGpu = anyToBoolean("show_gpu", DEFAULT_SHOW_GPU)
            val showRam = anyToBoolean("show_ram", DEFAULT_SHOW_RAM)
            val showTemp = anyToBoolean("show_temp", DEFAULT_SHOW_TEMP)
            val showRefreshRate = anyToBoolean("show_refresh_rate", DEFAULT_SHOW_REFRESH_RATE)
            val startOnBoot = anyToBoolean("start_on_boot", DEFAULT_START_ON_BOOT)

            val positionRaw = map["position"]
            val position = when (positionRaw) {
                is String -> when (positionRaw.lowercase()) {
                    "start" -> Position.START
                    "center" -> Position.CENTER
                    "end" -> Position.END
                    else -> DEFAULT_POSITION
                }
                else -> DEFAULT_POSITION
            }

            val intervalRaw = map["interval_s"]
            val interval = when (intervalRaw) {
                is Number -> {
                    val v = intervalRaw.toInt()
                    if (v == 1 || v == 2 || v == 5) v else DEFAULT_INTERVAL_S
                }
                is String -> {
                    val parsed = intervalRaw.toIntOrNull()
                    if (parsed == 1 || parsed == 2 || parsed == 5) parsed!! else DEFAULT_INTERVAL_S
                }
                else -> DEFAULT_INTERVAL_S
            }

            return OverlayConfig(
                showCpu = showCpu,
                showGpu = showGpu,
                showRam = showRam,
                showTemp = showTemp,
                showRefreshRate = showRefreshRate,
                position = position,
                intervalS = interval,
                startOnBoot = startOnBoot
            )
        }
    }
}
