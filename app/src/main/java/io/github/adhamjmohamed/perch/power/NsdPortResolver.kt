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

    /**
     * Return the port for ADB pairing/connect services, or null if the provided
     * service is not an ADB TLS service.
     */
    fun resolvePort(info: ServiceInfo): Int? {
        return when (info.serviceType) {
            PAIRING, CONNECT -> info.port
            else -> null
        }
    }
}
