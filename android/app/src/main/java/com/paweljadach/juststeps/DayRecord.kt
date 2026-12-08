package com.paweljadach.juststeps

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Steps and the daily goal that applied on that calendar day. */
data class DayRecord(
    val steps: Int,
    val goal: Int,
)

object DayHistoryCodec {
    private val dayFmt = DateTimeFormatter.ISO_LOCAL_DATE

    /** Line format: `yyyy-MM-dd|steps|goal` (one day per line). */
    fun encode(history: Map<LocalDate, DayRecord>): String =
        history.entries
            .sortedBy { it.key }
            .joinToString("\n") { (date, record) ->
                "${date.format(dayFmt)}|${record.steps}|${record.goal}"
            }

    fun decode(raw: String?): Map<LocalDate, DayRecord> {
        if (raw.isNullOrBlank()) return emptyMap()
        val out = linkedMapOf<LocalDate, DayRecord>()
        raw.lineSequence().forEach { line ->
            val parts = line.trim().split('|')
            if (parts.size != 3) return@forEach
            val date = runCatching { LocalDate.parse(parts[0], dayFmt) }.getOrNull() ?: return@forEach
            val steps = parts[1].toIntOrNull() ?: return@forEach
            val goal = parts[2].toIntOrNull() ?: return@forEach
            out[date] = DayRecord(steps = steps.coerceAtLeast(0), goal = goal.coerceAtLeast(1))
        }
        return out
    }
}
