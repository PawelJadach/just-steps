package com.paweljadach.juststeps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StepCounterMathTest {
    private val day = LocalDate.of(2026, 12, 8)
    private val nextDay = day.plusDays(1)

    private fun state(
        last: Float? = null,
        history: Map<LocalDate, DayRecord> = emptyMap(),
        goal: Int = 10_000,
    ) = StepCounterState(
        lastCounterValue = last,
        lastCounterAtMillis = if (last == null) null else 1_000L,
        history = history,
        dailyGoal = goal,
    )

    @Test
    fun firstReadingEstablishesBaselineWithoutAddingSteps() {
        val result = StepCounterMath.applyReading(
            currentCounter = 50_000f,
            readAtMillis = 2_000L,
            readDay = day,
            state = state(),
        )
        assertEquals(0, result.deltaApplied)
        assertEquals(0, result.daySteps)
        assertEquals(50_000f, result.state.lastCounterValue)
        assertFalse(result.rebooted)
        assertEquals(DayRecord(0, 10_000), result.state.history[day])
    }

    @Test
    fun normalDeltaAddsToSameDay() {
        val start = state(
            last = 1000f,
            history = mapOf(day to DayRecord(steps = 200, goal = 10_000)),
        )
        val result = StepCounterMath.applyReading(
            currentCounter = 1300f,
            readAtMillis = 3_000L,
            readDay = day,
            state = start,
        )
        assertEquals(300, result.deltaApplied)
        assertEquals(500, result.daySteps)
        assertFalse(result.rebooted)
        assertEquals(1300f, result.state.lastCounterValue)
    }

    @Test
    fun rebootTreatsNewCounterAsDelta() {
        val start = state(
            last = 40_000f,
            history = mapOf(day to DayRecord(steps = 4_000, goal = 8_000)),
        )
        val result = StepCounterMath.applyReading(
            currentCounter = 150f,
            readAtMillis = 4_000L,
            readDay = day,
            state = start,
        )
        assertTrue(result.rebooted)
        assertEquals(150, result.deltaApplied)
        assertEquals(4_150, result.daySteps)
        assertEquals(8_000, result.state.history[day]?.goal)
    }

    @Test
    fun midnightDeltaAttributedToNewDay() {
        val start = state(
            last = 2000f,
            history = mapOf(day to DayRecord(steps = 9000, goal = 10_000)),
        )
        val result = StepCounterMath.applyReading(
            currentCounter = 2200f,
            readAtMillis = 5_000L,
            readDay = nextDay,
            state = start,
        )
        assertEquals(200, result.deltaApplied)
        assertEquals(200, result.daySteps)
        assertEquals(9000, result.state.history[day]?.steps)
        assertEquals(200, result.state.history[nextDay]?.steps)
        assertEquals(10_000, result.state.history[nextDay]?.goal)
    }

    @Test
    fun preservesExistingGoalOnDay() {
        val start = state(
            last = 100f,
            history = mapOf(day to DayRecord(steps = 50, goal = 7_500)),
            goal = 12_000,
        )
        val result = StepCounterMath.applyReading(
            currentCounter = 175f,
            readAtMillis = 6_000L,
            readDay = day,
            state = start,
        )
        assertEquals(7_500, result.state.history[day]?.goal)
        assertEquals(125, result.daySteps)
    }
}
