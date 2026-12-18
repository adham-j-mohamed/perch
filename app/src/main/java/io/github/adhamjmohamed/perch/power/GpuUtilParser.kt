package io.github.adhamjmohamed.perch.power

object GpuUtilParser {
    /**
     * Parses the first integer in the text and returns it if in 0..100, otherwise null.
     */
    fun parse(text: String?): Int? {
        if (text == null) return null
        val m = Regex("(\\d+)").find(text)
        val num = m?.groupValues?.get(1)?.toIntOrNull() ?: return null
        if (num < 0 || num > 100) return null
        return num
    }
}
