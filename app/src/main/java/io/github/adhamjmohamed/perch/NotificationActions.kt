package io.github.adhamjmohamed.perch

/**
 * Small helper used by the OverlayService and tests to determine which action
 * labels should appear in the notification. Android limits visible actions to
 * three; we keep Pause/Resume, Settings/Reconnect and Close.
 */
object NotificationActions {
    fun actionLabels(paused: Boolean, showReconnect: Boolean): List<String> {
        val labels = mutableListOf<String>()
        labels += if (paused) "Resume" else "Pause"
        labels += if (showReconnect) "Reconnect" else "Settings"
        labels += "Close"
        return labels
    }
}
