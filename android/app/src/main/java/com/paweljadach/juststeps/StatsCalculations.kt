package com.paweljadach.juststeps

import java.time.LocalDate

data class WeekStats(
    val todaySteps: Int,
    val sevenDaySteps: List<Int>,
    val averagePerDay: Int,
    val bestDaySteps: Int,
    val bestDayDate: LocalDate?,
    val weekTotal: Int,
    val activityStreak: Int,
    val hasHistory: Boolean,
)

object StatsCalculations {
    const val DEFAULT_GOAL = 10_000
    const val MIN_GOAL = 1_000
    const val MAX_GOAL = 50_000
    const val GOAL_STEP = 500

    fun snapGoal(raw: Int): Int {
        val clamped = raw.coerceIn(MIN_GOAL, MAX_GOAL)
        val stepped = ((clamped - MIN_GOAL + GOAL_STEP / 2) / GOAL_STEP) * GOAL_STEP + MIN_GOAL
        return stepped.coerceIn(MIN_GOAL, MAX_GOAL)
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
            activityStreak = activityStreak(history, today),
            hasHistory = hasHistory,
        )
    }

    /**
     * Consecutive calendar days with any steps (> 0).
     * If today still has 0 steps, count from yesterday so an incomplete day does not break the streak.
     */
    fun activityStreak(history: Map<LocalDate, DayRecord>, today: LocalDate): Int {
        val start = if ((history[today]?.steps ?: 0) > 0) today else today.minusDays(1)
        var streak = 0
        var day = start
        while (true) {
            val steps = history[day]?.steps ?: 0
            if (steps <= 0) break
            streak += 1
            day = day.minusDays(1)
        }
        return streak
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
}
