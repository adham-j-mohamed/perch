package io.github.adhamjmohamed.perch.power

/**
 * Pure decision function used by the Reconnect flow and tests.
 * Returns true iff all of: power mode enabled, permission granted, on Wi‑Fi and SDK >= 30.
 */
fun shouldReconnect(enabled: Boolean, granted: Boolean, onWifi: Boolean, sdk: Int): Boolean {
    if (!enabled) return false
    if (!granted) return false
    if (!onWifi) return false
    if (sdk < 30) return false
    return true
}
