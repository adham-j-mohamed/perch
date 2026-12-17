package io.github.adhamjmohamed.perch

import io.github.adhamjmohamed.perch.power.NsdPortResolver
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NsdPortResolverTest {
    @Test
    fun `pairing service returns its port`() {
        val info = NsdPortResolver.ServiceInfo("_adb-tls-pairing._tcp", 12345)
        val port = NsdPortResolver.resolvePort(info)
        assertEquals(12345, port)
    }

    @Test
    fun `connect service returns its port`() {
        val info = NsdPortResolver.ServiceInfo("_adb-tls-connect._tcp", 5555)
        val port = NsdPortResolver.resolvePort(info)
        assertEquals(5555, port)
    }

    @Test
    fun `connect service with trailing dot returns its port`() {
        val info = NsdPortResolver.ServiceInfo("_adb-tls-connect._tcp.", 5555)
        val port = NsdPortResolver.resolvePort(info)
        assertEquals(5555, port)
    }

    @Test
    fun `connect service uppercase returns its port`() {
        val info = NsdPortResolver.ServiceInfo("_ADB-TLS-CONNECT._TCP", 5555)
        val port = NsdPortResolver.resolvePort(info)
        assertEquals(5555, port)
    }

    @Test
    fun `non adb service returns null`() {
        val info = NsdPortResolver.ServiceInfo("_http._tcp", 80)
        val port = NsdPortResolver.resolvePort(info)
        assertNull(port)
    }

    @Test
    fun `invalid port zero returns null`() {
        val info = NsdPortResolver.ServiceInfo("_adb-tls-connect._tcp", 0)
        val port = NsdPortResolver.resolvePort(info)
        assertNull(port)
    }

    @Test
    fun `invalid port too large returns null`() {
        val info = NsdPortResolver.ServiceInfo("_adb-tls-connect._tcp", 70000)
        val port = NsdPortResolver.resolvePort(info)
        assertNull(port)
    }
}
