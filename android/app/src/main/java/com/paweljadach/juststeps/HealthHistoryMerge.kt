package com.paweljadach.juststeps

import java.time.LocalDate

/** Daily step totals from an external read-only source (e.g. Health Connect). */
fun interface DailyStepsProvider {
    /**
     * Returns step totals keyed by local calendar day for
     * `[fromInclusive, toExclusive)`. Missing days mean no data.
     */
    suspend fun dailyTotals(
        fromInclusive: LocalDate,
        toExclusive: LocalDate,
    ): Map<LocalDate, Int>
}

data class HealthImportMergeResult(
    val history: Map<LocalDate, DayRecord>,
    /** Number of past days whose step value was written from the import. */
    val importedDayCount: Int,
)

object HealthHistoryMerge {
    /**
     * Overwrites past days with imported totals (set, never add).
     * Keeps each day's stored goal when present; otherwise uses [currentGoal].
     * Leaves [today] and future days untouched so the step counter stays authoritative.
     */
    fun mergePastDays(
        existing: Map<LocalDate, DayRecord>,
        imported: Map<LocalDate, Int>,
        today: LocalDate,
        currentGoal: Int,
    ): HealthImportMergeResult {
        val goalFallback = currentGoal.coerceAtLeast(1)
        val next = existing.toMutableMap()
        var importedDayCount = 0
        imported.forEach { (day, steps) ->
            if (day >= today) return@forEach
            val goal = existing[day]?.goal ?: goalFallback
            next[day] = DayRecord(steps = steps.coerceAtLeast(0), goal = goal)
            importedDayCount += 1
        }
        return HealthImportMergeResult(history = next, importedDayCount = importedDayCount)
    }
}
