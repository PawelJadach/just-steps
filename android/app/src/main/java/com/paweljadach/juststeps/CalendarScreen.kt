package com.paweljadach.juststeps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class CalendarMode { Week, Month }

@Composable
fun CalendarScreen(model: StepViewModel) {
    val history by model.history.collectAsState()
    var mode by remember { mutableStateOf(CalendarMode.Week) }
    var weekAnchor by remember { mutableStateOf(LocalDate.now()) }
    var monthAnchor by remember { mutableStateOf(YearMonth.now()) }
    var selectedDay by remember { mutableStateOf<CalendarDaySummary?>(null) }
    val locale = Locale.getDefault()
    val number = NumberFormat.getIntegerInstance(locale)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.nav_calendar),
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = JustepsColor.ink,
        )

        SegmentedControl(
            selected = mode,
            onSelect = { mode = it },
        )

        when (mode) {
            CalendarMode.Week -> {
                val week = remember(weekAnchor, history) {
                    CalendarCalculations.weekView(weekAnchor, history)
                }
                PeriodHeader(
                    title = weekRangeLabel(week.weekStart, locale),
                    onPrev = { weekAnchor = weekAnchor.minusWeeks(1) },
                    onNext = { weekAnchor = weekAnchor.plusWeeks(1) },
                )
                WeekList(week = week, number = number, onSelect = { selectedDay = it })
                MetricLine(
                    label = stringResource(R.string.calendar_week_total),
                    value = number.format(week.totalSteps),
                )
            }
            CalendarMode.Month -> {
                val month = remember(monthAnchor, history) {
                    CalendarCalculations.monthView(monthAnchor, history)
                }
                PeriodHeader(
                    title = CalendarCalculations.polishMonthTitle(monthAnchor, locale),
                    onPrev = { monthAnchor = monthAnchor.minusMonths(1) },
                    onNext = { monthAnchor = monthAnchor.plusMonths(1) },
                )
                MonthGrid(
                    month = month,
                    selected = selectedDay?.date,
                    onSelect = { selectedDay = it },
                )
                MetricLine(
                    label = stringResource(R.string.calendar_month_total),
                    value = number.format(month.totalSteps),
                )
            }
        }

        selectedDay?.let { day ->
            DayDetailCard(day = day, number = number)
        }
    }
}

@Composable
private fun SegmentedControl(
    selected: CalendarMode,
    onSelect: (CalendarMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(JustepsColor.panel, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SegmentButton(
            modifier = Modifier.weight(1f),
            label = stringResource(R.string.calendar_week),
            selected = selected == CalendarMode.Week,
            onClick = { onSelect(CalendarMode.Week) },
        )
        SegmentButton(
            modifier = Modifier.weight(1f),
            label = stringResource(R.string.calendar_month),
            selected = selected == CalendarMode.Month,
            onClick = { onSelect(CalendarMode.Month) },
        )
    }
}

@Composable
private fun SegmentButton(
    modifier: Modifier,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) JustepsColor.energy else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (selected) JustepsColor.bg else JustepsColor.muted,
        )
    }
}

@Composable
private fun PeriodHeader(
    title: String,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onPrev) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = JustepsColor.ink,
            )
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = JustepsColor.ink,
        )
        IconButton(onClick = onNext) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = JustepsColor.ink,
            )
        }
    }
}

@Composable
private fun WeekList(
    week: WeekCalendarView,
    number: NumberFormat,
    onSelect: (CalendarDaySummary) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        week.days.forEach { day ->
            val hasData = day.steps != null
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(JustepsColor.panel, RoundedCornerShape(14.dp))
                    .clickable { onSelect(day) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = day.date.format(
                            DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault()),
                        ),
                        fontFamily = MontserratFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = JustepsColor.ink,
                    )
                    Text(
                        text = if (hasData) number.format(day.steps) else stringResource(R.string.calendar_no_data),
                        fontFamily = MontserratFamily,
                        fontSize = 13.sp,
                        color = JustepsColor.muted,
                    )
                }
                if (day.goalReached) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(JustepsColor.energy, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = JustepsColor.bg,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthGrid(
    month: MonthCalendarView,
    selected: LocalDate?,
    onSelect: (CalendarDaySummary) -> Unit,
) {
    val weekdays = listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
        DayOfWeek.SATURDAY,
        DayOfWeek.SUNDAY,
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEach { dow ->
                Text(
                    text = CalendarCalculations.polishWeekdayNarrow(dow, Locale.getDefault()),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontFamily = MontserratFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = JustepsColor.muted,
                )
            }
        }
        month.cells.chunked(7).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { cell ->
                    Box(modifier = Modifier.weight(1f)) {
                        MonthCell(
                            cell = cell,
                            selected = cell?.date == selected,
                            onSelect = onSelect,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthCell(
    cell: CalendarDaySummary?,
    selected: Boolean,
    onSelect: (CalendarDaySummary) -> Unit,
) {
    if (cell == null) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        )
        return
    }
    val hasData = cell.steps != null
    val bg = when {
        cell.goalReached -> JustepsColor.energy
        hasData -> JustepsColor.panel
        else -> JustepsColor.bg
    }
    val fg = when {
        cell.goalReached -> JustepsColor.bg
        hasData -> JustepsColor.muted
        else -> JustepsColor.ringTrack
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .then(
                if (selected) Modifier.border(1.5.dp, JustepsColor.ink, RoundedCornerShape(10.dp))
                else Modifier,
            )
            .clickable { onSelect(cell) }
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = cell.date.dayOfMonth.toString(),
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (cell.goalReached) JustepsColor.bg else JustepsColor.ink,
        )
        Text(
            text = if (hasData) CalendarCalculations.formatCompactSteps(cell.steps!!) else "·",
            fontFamily = MontserratFamily,
            fontSize = 10.sp,
            color = fg,
        )
    }
}

@Composable
private fun DayDetailCard(day: CalendarDaySummary, number: NumberFormat) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(JustepsColor.panel, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = day.date.format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault()),
            ),
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = JustepsColor.ink,
        )
        Text(
            text = stringResource(
                R.string.calendar_day_steps,
                day.steps?.let { number.format(it) } ?: "—",
            ),
            fontFamily = MontserratFamily,
            fontSize = 14.sp,
            color = JustepsColor.muted,
        )
        Text(
            text = stringResource(
                R.string.calendar_day_goal,
                day.goal?.let { number.format(it) } ?: "—",
            ),
            fontFamily = MontserratFamily,
            fontSize = 14.sp,
            color = JustepsColor.muted,
        )
    }
}

@Composable
private fun MetricLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(JustepsColor.panel, RoundedCornerShape(14.dp))
            .padding(16.dp),
    ) {
        Text(
            text = label,
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = JustepsColor.muted,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = JustepsColor.energy,
        )
    }
}

private fun weekRangeLabel(weekStart: LocalDate, locale: Locale): String {
    val end = weekStart.plusDays(6)
    val fmt = DateTimeFormatter.ofPattern("d MMM", locale)
    return "${weekStart.format(fmt)} – ${end.format(fmt)}"
}
