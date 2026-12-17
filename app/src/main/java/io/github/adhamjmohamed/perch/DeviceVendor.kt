package io.github.adhamjmohamed.perch

object DeviceVendor {
    fun isXiaomiFamily(manufacturer: String?): Boolean {
        if (manufacturer == null) return false
        val m = manufacturer.trim().lowercase()
        if (m.isEmpty()) return false
        return m == "xiaomi" || m == "redmi" || m == "poco"
    }
}
