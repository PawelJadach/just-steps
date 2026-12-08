package com.paweljadach.juststeps

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

/** SharedPreferences-backed step history + hardware counter cursor. */
class StepCounterRepository(private val prefs: SharedPreferences) {
    fun loadState(): StepCounterState {
        val goal = StatsCalculations.coerceGoal(
            prefs.getInt(StepPrefs.KEY_GOAL, StatsCalculations.DEFAULT_GOAL),
        )
        val history = DayHistoryCodec.decode(prefs.getString(StepPrefs.KEY_HISTORY, null))
        val last = if (prefs.contains(StepPrefs.KEY_LAST_COUNTER)) {
            prefs.getFloat(StepPrefs.KEY_LAST_COUNTER, 0f)
        } else {
            null
        }
        val lastAt = if (prefs.contains(StepPrefs.KEY_LAST_COUNTER_AT)) {
            prefs.getLong(StepPrefs.KEY_LAST_COUNTER_AT, 0L)
        } else {
            null
        }
        return StepCounterState(
            lastCounterValue = last,
            lastCounterAtMillis = lastAt,
            history = history,
            dailyGoal = goal,
        )
    }

    fun applyAndPersist(
        currentCounter: Float,
        readAtMillis: Long = System.currentTimeMillis(),
        readDay: LocalDate = LocalDate.now(),
    ): StepCounterDeltaResult {
        val result = StepCounterMath.applyReading(
            currentCounter = currentCounter,
            readAtMillis = readAtMillis,
            readDay = readDay,
            state = loadState(),
        )
        persist(result)
        return result
    }

    fun todaySteps(day: LocalDate = LocalDate.now()): Int =
        loadState().history[day]?.steps
            ?: if (prefs.getString(StepPrefs.KEY_DAY, null) == day.toString()) {
                prefs.getInt(StepPrefs.KEY_COUNT, 0)
            } else {
                0
            }

    fun setDailyGoal(goal: Int) {
        require(StatsCalculations.isValidGoal(goal)) { "goal out of range: $goal" }
        val today = LocalDate.now()
        val state = loadState()
        val steps = state.history[today]?.steps ?: todaySteps(today)
        val history = state.history.toMutableMap()
        history[today] = DayRecord(steps = steps, goal = goal)
        prefs.edit()
            .putInt(StepPrefs.KEY_GOAL, goal)
            .putString(StepPrefs.KEY_HISTORY, DayHistoryCodec.encode(history))
            .putInt(StepPrefs.KEY_COUNT, steps)
            .putString(StepPrefs.KEY_DAY, today.toString())
            .apply()
    }

    fun setMockTodaySteps(steps: Int) {
        val today = LocalDate.now()
        val state = loadState()
        val history = state.history.toMutableMap()
        history[today] = DayRecord(steps = steps.coerceAtLeast(0), goal = state.dailyGoal)
        prefs.edit()
            .putInt(StepPrefs.KEY_COUNT, steps.coerceAtLeast(0))
            .putString(StepPrefs.KEY_DAY, today.toString())
            .putString(StepPrefs.KEY_HISTORY, DayHistoryCodec.encode(history))
            .apply()
    }

    /** Replaces the full per-day history map; preserves today's count key for the widget. */
    fun replaceHistory(history: Map<LocalDate, DayRecord>) {
        val today = LocalDate.now()
        val todaySteps = history[today]?.steps ?: todaySteps(today)
        prefs.edit()
            .putString(StepPrefs.KEY_HISTORY, DayHistoryCodec.encode(history))
            .putInt(StepPrefs.KEY_COUNT, todaySteps)
            .putString(StepPrefs.KEY_DAY, today.toString())
            .apply()
    }

    private fun persist(result: StepCounterDeltaResult) {
        val today = LocalDate.now()
        val todaySteps = result.state.history[today]?.steps ?: 0
        prefs.edit()
            .putFloat(StepPrefs.KEY_LAST_COUNTER, result.state.lastCounterValue ?: 0f)
            .putLong(StepPrefs.KEY_LAST_COUNTER_AT, result.state.lastCounterAtMillis ?: 0L)
            .putString(StepPrefs.KEY_HISTORY, DayHistoryCodec.encode(result.state.history))
            .putInt(StepPrefs.KEY_GOAL, result.state.dailyGoal)
            .putInt(StepPrefs.KEY_COUNT, todaySteps)
            .putString(StepPrefs.KEY_DAY, today.toString())
            // Drop legacy baseline so upgrades do not mix models.
            .remove(StepPrefs.KEY_BASELINE)
            .apply()
    }

    companion object {
        fun create(context: Context) = StepCounterRepository(StepPrefs.prefs(context))
    }
}
