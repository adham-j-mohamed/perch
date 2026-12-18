package io.github.adhamjmohamed.perch.power

/**
 * Policy that decides how long to wait before the next reconnect attempt.
 * Returns a delay in milliseconds for a given attempt number, or null to give up.
 */
class ReconnectPolicy {
    fun delayMs(attempt: Int): Long? = when (attempt) {
        0 -> 0L
        1 -> 5_000L
        2 -> 15_000L
        else -> null
    }
}
