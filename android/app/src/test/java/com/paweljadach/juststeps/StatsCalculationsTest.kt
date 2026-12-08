package com.paweljadach.juststeps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StatsCalculationsTest {
    private val today = LocalDate.of(2026, 5, 8)

    @Test
    fun weekStats_emptyHistory_isCleanEmpty() {
        val stats = StatsCalculations.weekStats(emptyMap(), today)
        assertFalse(stats.hasHistory)
        assertEquals(0, stats.todaySteps)
        assertEquals(listOf(0, 0, 0, 0, 0, 0, 0), stats.sevenDaySteps)
        assertEquals(0, stats.averagePerDay)
        assertEquals(0, stats.bestDaySteps)
        assertNull(stats.bestDayDate)
        assertEquals(0, stats.weekTotal)
        assertEquals(0, stats.activityStreak)
    }

    @Test
    fun weekStats_computesTotalsAverageAndBestDay() {
        val history = mapOf(
            today.minusDays(6) to DayRecord(1_000, 10_000),
            today.minusDays(5) to DayRecord(2_000, 10_000),
            today.minusDays(4) to DayRecord(12_000, 10_000),
            today.minusDays(3) to DayRecord(3_000, 10_000),
            today.minusDays(2) to DayRecord(4_000, 10_000),
            today.minusDays(1) to DayRecord(5_000, 10_000),
            today to DayRecord(6_000, 10_000),
        )
        val stats = StatsCalculations.weekStats(history, today)
        assertTrue(stats.hasHistory)
        assertEquals(6_000, stats.todaySteps)
        assertEquals(listOf(1_000, 2_000, 12_000, 3_000, 4_000, 5_000, 6_000), stats.sevenDaySteps)
        assertEquals(33_000, stats.weekTotal)
        assertEquals(33_000 / 7, stats.averagePerDay)
        assertEquals(12_000, stats.bestDaySteps)
        assertEquals(today.minusDays(4), stats.bestDayDate)
    }

    @Test
    fun activityStreak_countsConsecutiveDaysWithSteps() {
        val history = mapOf(
            today.minusDays(3) to DayRecord(100, 10_000),
            today.minusDays(2) to DayRecord(200, 10_000),
            today.minusDays(1) to DayRecord(300, 10_000),
            today to DayRecord(400, 10_000),
        )
        assertEquals(4, StatsCalculations.activityStreak(history, today))
    }

    @Test
    fun activityStreak_skipsIncompleteTodayWithZero() {
        val history = mapOf(
            today.minusDays(2) to DayRecord(100, 10_000),
            today.minusDays(1) to DayRecord(200, 10_000),
            today to DayRecord(0, 10_000),
        )
        assertEquals(2, StatsCalculations.activityStreak(history, today))
    }

    @Test
    fun activityStreak_breaksOnMissingDay() {
        val history = mapOf(
            today.minusDays(2) to DayRecord(100, 10_000),
            today to DayRecord(50, 10_000),
        )
        assertEquals(1, StatsCalculations.activityStreak(history, today))
    }

    @Test
    fun goalStreak_countsDaysMeetingStoredGoal() {
        val history = mapOf(
            today.minusDays(3) to DayRecord(10_000, 10_000),
            today.minusDays(2) to DayRecord(11_000, 10_000),
            today.minusDays(1) to DayRecord(9_999, 10_000),
            today to DayRecord(12_000, 10_000),
        )
        // Today met goal, but yesterday did not → streak is 1
        assertEquals(1, StatsCalculations.goalStreak(history, today))
    }

    @Test
    fun goalStreak_doesNotBreakWhenTodayIncomplete() {
        val history = mapOf(
            today.minusDays(2) to DayRecord(10_000, 10_000),
            today.minusDays(1) to DayRecord(10_500, 10_000),
            today to DayRecord(2_000, 10_000),
        )
        assertEquals(2, StatsCalculations.goalStreak(history, today))
    }

    @Test
    fun goalStreak_usesPerDayStoredGoal() {
        val history = mapOf(
            today.minusDays(2) to DayRecord(5_000, 5_000),
            today.minusDays(1) to DayRecord(5_000, 10_000),
            today to DayRecord(1_000, 10_000),
        )
        // Yesterday failed against its stored 10k goal → streak 0 from yesterday path
        assertEquals(0, StatsCalculations.goalStreak(history, today))
    }

    @Test
    fun goalStreak_includesTodayWhenMet() {
        val history = mapOf(
            today.minusDays(1) to DayRecord(10_000, 10_000),
            today to DayRecord(10_000, 10_000),
        )
        assertEquals(2, StatsCalculations.goalStreak(history, today))
    }

    @Test
    fun goalStreak_emptyIsZero() {
        assertEquals(0, StatsCalculations.goalStreak(emptyMap(), today))
    }

    @Test
    fun snapGoal_roundsToFiveHundredWithinBounds() {
        assertEquals(10_000, StatsCalculations.snapGoal(10_100))
        assertEquals(1_000, StatsCalculations.snapGoal(100))
        assertEquals(50_000, StatsCalculations.snapGoal(99_999))
        assertEquals(7_500, StatsCalculations.snapGoal(7_400))
    }

    @Test
    fun dayHistoryCodec_roundTrips() {
        val history = mapOf(
            LocalDate.of(2026, 5, 7) to DayRecord(8_000, 10_000),
            LocalDate.of(2026, 5, 8) to DayRecord(12_000, 9_500),
        )
        val encoded = DayHistoryCodec.encode(history)
        assertEquals(history, DayHistoryCodec.decode(encoded))
        assertTrue(DayHistoryCodec.decode(null).isEmpty())
        assertTrue(DayHistoryCodec.decode("").isEmpty())
    }
}
