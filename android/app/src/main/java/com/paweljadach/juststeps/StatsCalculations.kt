package com.paweljadach.juststeps

import java.time.LocalDate

data class WeekStats(
    val todaySteps: Int,
    val sevenDaySteps: List<Int>,
    val averagePerDay: Int,
    val bestDaySteps: Int,
    val bestDayDate: LocalDate?,
    val weekTotal: Int,
    val goalStreak: Int,
    val longestGoalStreak: Int,
    val hasHistory: Boolean,
)

object StatsCalculations {
    const val DEFAULT_GOAL = 10_000
    const val MIN_GOAL = 1_000
    const val MAX_GOAL = 100_000

    fun isValidGoal(raw: Int): Boolean = raw in MIN_GOAL..MAX_GOAL

    /** Coerce a stored value into the allowed range (used when loading prefs). */
    fun coerceGoal(raw: Int): Int = raw.coerceIn(MIN_GOAL, MAX_GOAL)

    fun parseGoalInput(raw: String): Int? {
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        return digits.toIntOrNull()
    }

    fun lastSevenDays(today: LocalDate): List<LocalDate> =
        (6 downTo 0).map { today.minusDays(it.toLong()) }

    fun weekStats(history: Map<LocalDate, DayRecord>, today: LocalDate): WeekStats {
        val days = lastSevenDays(today)
        val seven = days.map { history[it]?.steps ?: 0 }
        val todaySteps = history[today]?.steps ?: 0
        val weekTotal = seven.sum()
        val bestIndex = seven.indices.maxByOrNull { seven[it] }
        val bestSteps = bestIndex?.let { seven[it] } ?: 0
        val bestDate = if (bestSteps > 0 && bestIndex != null) days[bestIndex] else null
        val hasHistory = history.values.any { it.steps > 0 }
        return WeekStats(
            todaySteps = todaySteps,
            sevenDaySteps = seven,
            averagePerDay = if (hasHistory) weekTotal / 7 else 0,
            bestDaySteps = bestSteps,
            bestDayDate = bestDate,
            weekTotal = weekTotal,
            goalStreak = goalStreak(history, today),
            longestGoalStreak = longestGoalStreak(history),
            hasHistory = hasHistory,
        )
    }

    /**
     * Consecutive days where steps >= that day's stored goal.
     * If today's goal is not reached yet, do not break the streak — count from yesterday.
     */
    fun goalStreak(history: Map<LocalDate, DayRecord>, today: LocalDate): Int {
        val todayRecord = history[today]
        val start = if (todayRecord != null && todayRecord.steps >= todayRecord.goal) {
            today
        } else {
            today.minusDays(1)
        }
        var streak = 0
        var day = start
        while (true) {
            val record = history[day] ?: break
            if (record.steps < record.goal) break
            streak += 1
            day = day.minusDays(1)
        }
        return streak
    }

    /** Longest run of consecutive calendar days that each met their stored goal. */
    fun longestGoalStreak(history: Map<LocalDate, DayRecord>): Int {
        if (history.isEmpty()) return 0
        val metDays = history
            .filter { (_, record) -> record.steps >= record.goal }
            .keys
            .sorted()
        if (metDays.isEmpty()) return 0

        var longest = 1
        var current = 1
        for (i in 1 until metDays.size) {
            if (metDays[i] == metDays[i - 1].plusDays(1)) {
                current += 1
                if (current > longest) longest = current
            } else {
                current = 1
            }
        }
        return longest
    }
}
