package io.github.adhamjmohamed.perch

import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationActionsTest {
    @Test
    fun showsReconnectWhenRequested() {
        val labels = NotificationActions.actionLabels(paused = false, showReconnect = true)
        assertEquals(listOf("Pause", "Reconnect", "Close"), labels)
    }

    @Test
    fun showsSettingsOtherwise() {
        val labels = NotificationActions.actionLabels(paused = true, showReconnect = false)
        assertEquals(listOf("Resume", "Settings", "Close"), labels)
    }
}
