package io.github.adhamjmohamed.perch.power

/**
 * Small singleton that holds the current PowerState for simple cross-component
 * communication. It is intentionally minimal and test-friendly.
 */
object PowerStateHolder {
    @Volatile
    var state: PowerState = PowerState.OFF
}
