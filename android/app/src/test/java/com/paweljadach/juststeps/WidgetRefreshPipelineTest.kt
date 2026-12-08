package com.paweljadach.juststeps

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class WidgetRefreshPipelineTest {
    @Test
    fun pipeline_alwaysRefreshesWidgetAfterPersist() = runBlocking {
        var persisted = false
        var refreshed = false
        val outcome = StepSampleRefreshPipeline.run(
            readCounter = { 100f },
            persistCounter = { persisted = true },
            refreshWidget = { refreshed = true },
        )
        assertTrue(outcome.persistedCounter)
        assertTrue(outcome.refreshedWidget)
        assertTrue(persisted)
        assertTrue(refreshed)
    }

    @Test
    fun pipeline_refreshesWidgetEvenWithoutSensorReading() = runBlocking {
        var refreshed = false
        val outcome = StepSampleRefreshPipeline.run(
            readCounter = { null },
            persistCounter = { error("should not persist") },
            refreshWidget = { refreshed = true },
        )
        assertFalse(outcome.persistedCounter)
        assertTrue(outcome.refreshedWidget)
        assertTrue(refreshed)
    }

    @Test
    fun nextMidnight_isStartOfFollowingLocalDay() {
        // 2026-05-08 15:30 UTC → next midnight UTC is 2026-05-09 00:00
        val now = LocalDate.of(2026, 5, 8)
            .atTime(15, 30)
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli()
        val next = WidgetRefreshScheduler.nextMidnightEpochMillis(now, ZoneOffset.UTC)
        val expected = LocalDate.of(2026, 5, 9)
            .atStartOfDay()
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli()
        assertEquals(expected, next)
    }

    @Test
    fun dayRollover_widgetShowsZeroWhenLastDayWasYesterday() {
        val today = LocalDate.of(2026, 5, 9)
        val yesterday = today.minusDays(1)
        val steps = StepSampleRefreshPipeline.expectedWidgetStepsAfterDayRollover(
            history = mapOf(yesterday to DayRecord(12_000, 10_000)),
            lastDayKey = yesterday.toString(),
            lastCount = 12_000,
            today = today,
        )
        assertEquals(0, steps)
    }

    @Test
    fun dayRollover_usesTodayHistoryWhenPresent() {
        val today = LocalDate.of(2026, 5, 9)
        val steps = StepSampleRefreshPipeline.expectedWidgetStepsAfterDayRollover(
            history = mapOf(today to DayRecord(42, 10_000)),
            lastDayKey = today.minusDays(1).toString(),
            lastCount = 12_000,
            today = today,
        )
        assertEquals(42, steps)
    }
}
