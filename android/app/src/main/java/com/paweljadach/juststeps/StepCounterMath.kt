package com.paweljadach.juststeps

import java.time.LocalDate

/** Immutable counter + history snapshot used by the sampler and WorkManager. */
data class StepCounterState(
    val lastCounterValue: Float?,
    val lastCounterAtMillis: Long?,
    val history: Map<LocalDate, DayRecord>,
    val dailyGoal: Int,
)

data class StepCounterDeltaResult(
    val state: StepCounterState,
    /** Absolute steps for [readDay] after applying the delta. */
    val daySteps: Int,
    /** Steps added by this reading (0 on first sample). */
    val deltaApplied: Int,
    val rebooted: Boolean,
)

/**
 * Pure delta logic for [android.hardware.Sensor.TYPE_STEP_COUNTER].
 *
 * - First reading establishes the baseline and adds 0 (avoids dumping lifetime steps).
 * - If the counter shrank, the device rebooted: treat the new value as the delta.
 * - Otherwise add `current - last` to the local calendar day of the read.
 * - A delta that spans midnight is attributed entirely to the new day (acceptable).
 */
object StepCounterMath {
    fun applyReading(
        currentCounter: Float,
        readAtMillis: Long,
        readDay: LocalDate,
        state: StepCounterState,
    ): StepCounterDeltaResult {
        val last = state.lastCounterValue
        val rebooted = last != null && currentCounter < last
        val delta = when {
            last == null -> 0f
            rebooted -> currentCounter.coerceAtLeast(0f)
            else -> (currentCounter - last).coerceAtLeast(0f)
        }
        val deltaInt = delta.toInt().coerceAtLeast(0)
        val existing = state.history[readDay]
        val goal = existing?.goal ?: state.dailyGoal.coerceAtLeast(1)
        val daySteps = (existing?.steps ?: 0) + deltaInt
        val nextHistory = state.history.toMutableMap().apply {
            this[readDay] = DayRecord(steps = daySteps, goal = goal)
        }
        return StepCounterDeltaResult(
            state = StepCounterState(
                lastCounterValue = currentCounter,
                lastCounterAtMillis = readAtMillis,
                history = nextHistory,
                dailyGoal = state.dailyGoal,
            ),
            daySteps = daySteps,
            deltaApplied = deltaInt,
            rebooted = rebooted,
        )
    }
}
