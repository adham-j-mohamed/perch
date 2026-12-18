package io.github.adhamjmohamed.perch.power

/**
 * UI-level state for the Power mode screen.
 */
enum class PowerUi {
    NEEDS_ANDROID_11,
    NEEDS_WIFI,
    READY_TO_PAIR,
    PAIRING,
    CONNECTED,
    ERROR
}

/**
 * Derive a PowerUi from whether the device supports the feature, whether it's on Wi‑Fi and the current PowerState.
 * Order of checks: unsupported -> no-wifi -> power state mapping.
 */
fun uiState(supported: Boolean, onWifi: Boolean, power: PowerState): PowerUi {
    if (!supported) return PowerUi.NEEDS_ANDROID_11
    if (!onWifi) return PowerUi.NEEDS_WIFI
    return when (power) {
        PowerState.OFF -> PowerUi.READY_TO_PAIR
        PowerState.PAIRING -> PowerUi.PAIRING
        PowerState.CONNECTED -> PowerUi.CONNECTED
        PowerState.ERROR -> PowerUi.ERROR
    }
}
