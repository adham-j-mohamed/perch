package io.github.adhamjmohamed.perch.power

import kotlin.math.round

object ProcStatParser {
    /**
     * Parses the first "cpu" aggregate line from /proc/stat text. Returns list of Long counters or null.
     */
    private fun parseCpuLine(text: String?): List<Long>? {
        if (text == null) return null
        val line = text.lineSequence().firstOrNull { it.startsWith("cpu ") } ?: return null
        val parts = line.trim().split(Regex("\\s+"))
        // parts[0] == "cpu"
        if (parts.size < 5) return null
        val nums = mutableListOf<Long>()
        for (i in 1 until parts.size) {
            val v = parts[i].toLongOrNull() ?: return null
            nums.add(v)
        }
        return nums
    }

    /**
     * Given a previous and current /proc/stat text, compute CPU busy percent as Int (0..100), or null when not computable.
     * Busy = user + nice + system + irq + softirq + steal
     * Total = busy + idle + iowait
     */
    fun computePercent(prevText: String?, currText: String?): Int? {
        val prev = parseCpuLine(prevText) ?: return null
        val curr = parseCpuLine(currText) ?: return null
        // Ensure same length by padding with zeros
        val maxLen = maxOf(prev.size, curr.size)
        val p = prev + List(maxLen - prev.size) { 0L }
        val c = curr + List(maxLen - curr.size) { 0L }
        // If any counter decreased, return null
        for (i in 0 until maxLen) {
            if (c[i] < p[i]) return null
        }
        // indexes: 0=user,1=nice,2=system,3=idle,4=iowait,5=irq,6=softirq,7=steal (if present)
        val user = c.getOrElse(0) { 0L } - p.getOrElse(0) { 0L }
        val nice = c.getOrElse(1) { 0L } - p.getOrElse(1) { 0L }
        val system = c.getOrElse(2) { 0L } - p.getOrElse(2) { 0L }
        val idle = c.getOrElse(3) { 0L } - p.getOrElse(3) { 0L }
        val iowait = c.getOrElse(4) { 0L } - p.getOrElse(4) { 0L }
        val irq = c.getOrElse(5) { 0L } - p.getOrElse(5) { 0L }
        val softirq = c.getOrElse(6) { 0L } - p.getOrElse(6) { 0L }
        val steal = c.getOrElse(7) { 0L } - p.getOrElse(7) { 0L }

        val busyDelta = user + nice + system + irq + softirq + steal
        val totalDelta = busyDelta + idle + iowait
        if (totalDelta <= 0L) return null
        val percent = (busyDelta.toDouble() / totalDelta.toDouble()) * 100.0
        return round(percent).toInt().coerceIn(0, 100)
    }
}
