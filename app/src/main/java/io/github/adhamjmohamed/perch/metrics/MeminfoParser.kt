package io.github.adhamjmohamed.perch.metrics

/**
 * Parses dumpsys meminfo output for the "Total PSS by process:" (preferred) or
 * "Total RSS by process:" sections. Returns a list of pairs (package, MB)
 * sorted by MB descending. Process names with ":" (services) are attributed
 * to their base package (part before the colon).
 */
object MeminfoParser {
    fun parse(text: String): List<Pair<String, Long>> {
        if (text.isBlank()) return emptyList()
        val lines = text.lines()
        var startIndex = -1
        var sectionType: String? = null
        for (i in lines.indices) {
            val l = lines[i]
            if (l.contains("Total PSS by process:")) {
                startIndex = i + 1
                sectionType = "PSS"
                break
            }
            if (l.contains("Total RSS by process:")) {
                startIndex = i + 1
                sectionType = "RSS"
                break
            }
        }
        if (startIndex == -1) return emptyList()
        val totals = mutableMapOf<String, Long>()
        val regex = Regex("^\\s*([\\d,]+)K:\\s*([^\\s(]+)")
        for (i in startIndex until lines.size) {
            val line = lines[i]
            if (line.isBlank()) break
            val m = regex.find(line) ?: continue
            val numStr = m.groupValues[1].replace(",", "")
            val proc = m.groupValues[2]
            val kb = try { numStr.toLong() } catch (e: NumberFormatException) { continue }
            val pkg = proc.split(":")[0]
            totals[pkg] = (totals[pkg] ?: 0L) + kb
        }
        // convert KB to MB (integer division) and sort
        return totals.map { Pair(it.key, it.value / 1024) }
            .sortedByDescending { it.second }
    }
}
