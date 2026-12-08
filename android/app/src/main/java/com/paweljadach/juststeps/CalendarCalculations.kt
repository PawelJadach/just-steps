package com.paweljadach.juststeps

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

data class CalendarDaySummary(
    val date: LocalDate,
    val steps: Int?,
    val goal: Int?,
) {
    val goalReached: Boolean
        get() {
            val s = steps ?: return false
            val g = goal ?: return false
            return s >= g
        }
}

data class WeekCalendarView(
    val weekStart: LocalDate,
    val days: List<CalendarDaySummary>,
    val totalSteps: Int,
)

data class MonthCalendarView(
    val yearMonth: YearMonth,
    /** Always a multiple of 7; null = day outside the month. */
    val cells: List<CalendarDaySummary?>,
    val totalSteps: Int,
)

object CalendarCalculations {
    fun weekStartMonday(day: LocalDate): LocalDate =
        day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun weekView(anchor: LocalDate, history: Map<LocalDate, DayRecord>): WeekCalendarView {
        val start = weekStartMonday(anchor)
        val days = (0..6).map { offset ->
            val date = start.plusDays(offset.toLong())
            summaryFor(date, history)
        }
        return WeekCalendarView(
            weekStart = start,
            days = days,
            totalSteps = days.sumOf { it.steps ?: 0 },
        )
    }

    fun monthView(yearMonth: YearMonth, history: Map<LocalDate, DayRecord>): MonthCalendarView {
        val first = yearMonth.atDay(1)
        val lead = first.dayOfWeek.value - DayOfWeek.MONDAY.value // Monday=0 … Sunday=6
        val daysInMonth = yearMonth.lengthOfMonth()
        val cells = mutableListOf<CalendarDaySummary?>()
        repeat(lead) { cells += null }
        for (day in 1..daysInMonth) {
            cells += summaryFor(yearMonth.atDay(day), history)
        }
        while (cells.size % 7 != 0) {
            cells += null
        }
        val total = (1..daysInMonth).sumOf { d -> history[yearMonth.atDay(d)]?.steps ?: 0 }
        return MonthCalendarView(yearMonth = yearMonth, cells = cells, totalSteps = total)
    }

    fun formatCompactSteps(steps: Int): String {
        if (steps < 1_000) return steps.toString()
        val thousands = steps / 1000.0
        val rounded = (thousands * 10.0).roundToInt() / 10.0
        val whole = rounded.toInt()
        val frac = ((rounded * 10).roundToInt()) % 10
        return if (frac == 0) "${whole}k" else "$whole,${frac}k"
    }

    fun polishMonthTitle(yearMonth: YearMonth, locale: Locale = Locale.forLanguageTag("pl-PL")): String {
        val name = yearMonth.month.getDisplayName(java.time.format.TextStyle.FULL_STANDALONE, locale)
        val capitalized = name.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
        return "$capitalized ${yearMonth.year}"
    }

    fun polishWeekdayNarrow(day: DayOfWeek, locale: Locale = Locale.forLanguageTag("pl-PL")): String =
        day.getDisplayName(java.time.format.TextStyle.NARROW, locale)

    private fun summaryFor(date: LocalDate, history: Map<LocalDate, DayRecord>): CalendarDaySummary {
        val record = history[date]
        return CalendarDaySummary(
            date = date,
            steps = record?.steps,
            goal = record?.goal,
        )
    }
}
