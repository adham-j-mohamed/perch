package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.notification.PairingNotification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PairingReplyTest {
    @Test
    fun parsesOrRejects() {
        assertEquals("123456", PairingNotification.parseReply(" 123456 "))
        assertNull(PairingNotification.parseReply("12ab"))
        assertNull(PairingNotification.parseReply(null))
    }
}
