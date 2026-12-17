package io.github.adhamjmohamed.perch.power

/**
 * Small helper to extract the port for ADB TLS services discovered via NSD.
 *
 * This keeps production code independent from Android's NsdServiceInfo in unit tests.
 */
object NsdPortResolver {
    private val PAIRING = "_adb-tls-pairing._tcp"
    private val CONNECT = "_adb-tls-connect._tcp"

    /**
     * A minimal, testable representation of the information we care about from
     * android.net.nsd.NsdServiceInfo.
     */
    data class ServiceInfo(val serviceType: String, val port: Int)

    private fun normalizeType(type: String): String {
        // Remove one trailing dot if present and lower-case for case-insensitive comparison
        return if (type.endsWith('.')) type.dropLast(1).lowercase() else type.lowercase()
    }

    fun isPairing(type: String): Boolean = normalizeType(type) == PAIRING

    fun isConnect(type: String): Boolean = normalizeType(type) == CONNECT

    /**
     * Return the port for ADB pairing/connect services, or null if the provided
     * service is not an ADB TLS service or the port is out of the valid range.
     */
    fun resolvePort(info: ServiceInfo): Int? {
        val port = info.port
        if (port <= 0 || port > 65535) return null

        val t = normalizeType(info.serviceType)
        return when (t) {
            PAIRING, CONNECT -> port
            else -> null
        }
    }
}
