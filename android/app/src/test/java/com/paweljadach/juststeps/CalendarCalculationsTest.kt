package com.paweljadach.juststeps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class CalendarCalculationsTest {
    @Test
    fun weekView_groupsMondayThroughSundayWithTotals() {
        // 2026-05-08 is a Friday
        val friday = LocalDate.of(2026, 5, 8)
        val monday = LocalDate.of(2026, 5, 4)
        val history = mapOf(
            monday to DayRecord(1_000, 10_000),
            monday.plusDays(2) to DayRecord(12_000, 10_000),
            friday to DayRecord(5_000, 10_000),
        )
        val week = CalendarCalculations.weekView(friday, history)
        assertEquals(monday, week.weekStart)
        assertEquals(7, week.days.size)
        assertEquals(DayOfWeek.MONDAY, week.days.first().date.dayOfWeek)
        assertEquals(DayOfWeek.SUNDAY, week.days.last().date.dayOfWeek)
        assertEquals(1_000, week.days[0].steps)
        assertNull(week.days[1].steps)
        assertEquals(12_000, week.days[2].steps)
        assertTrue(week.days[2].goalReached)
        assertFalse(week.days[0].goalReached)
        assertEquals(18_000, week.totalSteps)
    }

    @Test
    fun weekView_emptyHistory_hasZeroTotal() {
        val week = CalendarCalculations.weekView(LocalDate.of(2026, 5, 8), emptyMap())
        assertEquals(0, week.totalSteps)
        assertTrue(week.days.all { it.steps == null })
    }

    @Test
    fun monthView_mondayFirstWithPaddingAndOutsideNull() {
        // May 2026 starts on Friday → 4 leading nulls (Mon–Thu)
        val month = YearMonth.of(2026, 5)
        val history = mapOf(
            LocalDate.of(2026, 5, 1) to DayRecord(8_000, 10_000),
            LocalDate.of(2026, 5, 10) to DayRecord(11_000, 10_000),
        )
        val view = CalendarCalculations.monthView(month, history)
        assertEquals(4, view.cells.takeWhile { it == null }.size)
        assertEquals(LocalDate.of(2026, 5, 1), view.cells[4]?.date)
        assertEquals(8_000, view.cells[4]?.steps)
        assertFalse(view.cells[4]!!.goalReached)
        val tenth = view.cells.first { it?.date == LocalDate.of(2026, 5, 10) }
        assertTrue(tenth!!.goalReached)
        assertEquals(19_000, view.totalSteps)
        assertEquals(0, view.cells.size % 7)
        assertTrue(view.cells.takeLastWhile { it == null }.isNotEmpty() || view.cells.last() != null)
    }

    @Test
    fun formatCompactSteps_usesPolishCommaThousands() {
        assertEquals("999", CalendarCalculations.formatCompactSteps(999))
        assertEquals("1k", CalendarCalculations.formatCompactSteps(1_000))
        assertEquals("8,2k", CalendarCalculations.formatCompactSteps(8_200))
        assertEquals("12k", CalendarCalculations.formatCompactSteps(12_049))
    }
}
