package io.github.adhamjmohamed.perch

object IntentLauncher {
    fun <T> firstThatStarts(candidates: List<T>, start: (T) -> Boolean): T? {
        for (c in candidates) {
            val ok = try {
                start(c)
            } catch (e: Exception) {
                false
            }
            if (ok) return c
        }
        return null
    }
}
