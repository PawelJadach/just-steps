import SwiftUI

private enum CalendarMode: CaseIterable, Identifiable {
    case week, month
    var id: String { title }
    var title: String {
        switch self {
        case .week: String(localized: "calendar_week")
        case .month: String(localized: "calendar_month")
        }
    }
}

struct CalendarTab: View {
    @EnvironmentObject private var steps: StepStore
    @Environment(\.locale) private var locale
    @State private var mode: CalendarMode = .week
    @State private var anchor = Date()
    @State private var selectedDay: CalendarDayInfo?

    private var appCalendar: Calendar {
        var cal = Calendar.current
        cal.locale = locale
        cal.firstWeekday = 2
        return cal
    }

    private var monthTitleFormatter: DateFormatter {
        let f = DateFormatter()
        f.locale = locale
        f.dateFormat = "LLLL yyyy"
        return f
    }

    private var weekRangeFormatter: DateFormatter {
        let f = DateFormatter()
        f.locale = locale
        f.dateFormat = "d MMM"
        return f
    }

    private var weekdaySymbols: [String] {
        let f = DateFormatter()
        f.locale = locale
        let symbols = f.veryShortWeekdaySymbols ?? ["M", "T", "W", "T", "F", "S", "S"]
        // Rotate so Monday is first (Calendar firstWeekday = 2).
        return Array(symbols[1...]) + [symbols[0]]
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                Text(String(localized: "calendar_title"))
                    .font(JustepsFont.bold(28))
                    .foregroundStyle(JustepsColor.ink)

                Picker(String(localized: "calendar_range"), selection: $mode) {
                    ForEach(CalendarMode.allCases) { item in
                        Text(item.title).tag(item)
                    }
                }
                .pickerStyle(.segmented)
                .colorMultiply(JustepsColor.energy)

                switch mode {
                case .week:
                    weekSection
                case .month:
                    monthSection
                }

                if let selectedDay {
                    dayDetail(selectedDay)
                }
            }
            .padding(24)
            .padding(.bottom, 12)
        }
    }

    private var weekDays: [CalendarDayInfo] {
        CalendarStats.weekDays(
            containing: anchor,
            history: steps.history,
            calendar: appCalendar,
            dayKey: steps.dayKey(for:)
        )
    }

    private var weekSection: some View {
        let days = weekDays
        let total = CalendarStats.weekTotal(days: days)
        return VStack(alignment: .leading, spacing: 14) {
            navigationHeader(
                title: weekTitle(days),
                onPrev: { shiftWeek(-1) },
                onNext: { shiftWeek(1) }
            )

            VStack(spacing: 8) {
                ForEach(days, id: \.key) { day in
                    Button {
                        selectedDay = day
                    } label: {
                        HStack {
                            Text(weekdayName(day.date))
                                .font(JustepsFont.bold(14))
                                .foregroundStyle(JustepsColor.ink)
                                .frame(width: 36, alignment: .leading)
                            Text(dayNumber(day.date))
                                .font(JustepsFont.regular(13))
                                .foregroundStyle(JustepsColor.muted)
                            Spacer()
                            if day.hasData {
                                Text(day.steps.formatted(.number.grouping(.automatic)))
                                    .font(JustepsFont.bold(15))
                                    .foregroundStyle(day.metGoal ? JustepsColor.energy : JustepsColor.ink)
                                    .monospacedDigit()
                                if day.metGoal {
                                    Image(systemName: "checkmark.circle.fill")
                                        .foregroundStyle(JustepsColor.energy)
                                        .font(.system(size: 14, weight: .semibold))
                                }
                            } else {
                                Text("—")
                                    .font(JustepsFont.regular(15))
                                    .foregroundStyle(JustepsColor.muted)
                            }
                        }
                        .padding(.vertical, 10)
                        .padding(.horizontal, 12)
                        .background(
                            RoundedRectangle(cornerRadius: 12, style: .continuous)
                                .fill(JustepsColor.panel)
                        )
                    }
                    .buttonStyle(.plain)
                }
            }

            Text(String(localized: "week_total \(total.formatted(.number.grouping(.automatic)))"))
                .font(JustepsFont.bold(14))
                .foregroundStyle(JustepsColor.ink)
        }
    }

    private var monthCells: [CalendarDayInfo] {
        CalendarStats.monthGrid(
            containing: anchor,
            history: steps.history,
            calendar: appCalendar,
            dayKey: steps.dayKey(for:)
        )
    }

    private var monthSection: some View {
        let cells = monthCells
        let total = CalendarStats.monthTotal(days: cells)
        return VStack(alignment: .leading, spacing: 14) {
            navigationHeader(
                title: monthTitleFormatter.string(from: anchor).capitalized,
                onPrev: { shiftMonth(-1) },
                onNext: { shiftMonth(1) }
            )

            HStack(spacing: 0) {
                ForEach(weekdaySymbols, id: \.self) { symbol in
                    Text(symbol.uppercased())
                        .font(JustepsFont.bold(10))
                        .foregroundStyle(JustepsColor.muted)
                        .frame(maxWidth: .infinity)
                }
            }

            let columns = Array(repeating: GridItem(.flexible(), spacing: 6), count: 7)
            LazyVGrid(columns: columns, spacing: 6) {
                ForEach(cells, id: \.key) { day in
                    Button {
                        if day.isInFocusedMonth {
                            selectedDay = day
                        }
                    } label: {
                        monthCell(day)
                    }
                    .buttonStyle(.plain)
                    .disabled(!day.isInFocusedMonth)
                }
            }

            Text(String(localized: "month_total \(total.formatted(.number.grouping(.automatic)))"))
                .font(JustepsFont.bold(14))
                .foregroundStyle(JustepsColor.ink)
        }
    }

    private func monthCell(_ day: CalendarDayInfo) -> some View {
        let textColor: Color = {
            if !day.isInFocusedMonth { return JustepsColor.muted.opacity(0.35) }
            if !day.hasData { return JustepsColor.muted }
            return day.metGoal ? JustepsColor.bg : JustepsColor.ink.opacity(0.75)
        }()
        let fill: Color = {
            if !day.isInFocusedMonth || !day.hasData { return JustepsColor.panel.opacity(day.isInFocusedMonth ? 1 : 0.4) }
            return day.metGoal ? JustepsColor.energy : JustepsColor.ringTrack
        }()

        return VStack(spacing: 2) {
            Text("\(appCalendar.component(.day, from: day.date))")
                .font(JustepsFont.bold(11))
                .foregroundStyle(day.isInFocusedMonth ? JustepsColor.muted : JustepsColor.muted.opacity(0.35))
            Text(day.hasData && day.isInFocusedMonth ? CalendarStats.compactSteps(day.steps, locale: locale) : " ")
                .font(JustepsFont.bold(11))
                .foregroundStyle(textColor)
                .lineLimit(1)
                .minimumScaleFactor(0.7)
        }
        .frame(maxWidth: .infinity, minHeight: 48)
        .padding(.vertical, 4)
        .background(
            RoundedRectangle(cornerRadius: 10, style: .continuous)
                .fill(fill)
        )
    }

    private func dayDetail(_ day: CalendarDayInfo) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(detailTitle(day.date))
                .font(JustepsFont.bold(14))
                .foregroundStyle(JustepsColor.ink)
            if let record = day.record {
                let stepsText = record.steps.formatted(.number.grouping(.automatic))
                let goalText = record.goal.formatted(.number.grouping(.automatic))
                Text(String(localized: "steps_over_goal \(stepsText) \(goalText)"))
                    .font(JustepsFont.regular(14))
                    .foregroundStyle(record.steps >= max(record.goal, 1) ? JustepsColor.energy : JustepsColor.muted)
            } else {
                Text(String(localized: "no_data_for_day"))
                    .font(JustepsFont.regular(14))
                    .foregroundStyle(JustepsColor.muted)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(JustepsColor.panel)
        )
    }

    private func navigationHeader(title: String, onPrev: @escaping () -> Void, onNext: @escaping () -> Void) -> some View {
        HStack {
            Button(action: onPrev) {
                Image(systemName: "chevron.left")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(JustepsColor.energy)
                    .frame(width: 36, height: 36)
            }
            .buttonStyle(.plain)
            Spacer()
            Text(title)
                .font(JustepsFont.bold(16))
                .foregroundStyle(JustepsColor.ink)
            Spacer()
            Button(action: onNext) {
                Image(systemName: "chevron.right")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(JustepsColor.energy)
                    .frame(width: 36, height: 36)
            }
            .buttonStyle(.plain)
        }
    }

    private func shiftWeek(_ delta: Int) {
        if let next = appCalendar.date(byAdding: .day, value: 7 * delta, to: anchor) {
            anchor = next
            selectedDay = nil
        }
    }

    private func shiftMonth(_ delta: Int) {
        if let next = appCalendar.date(byAdding: .month, value: delta, to: anchor) {
            anchor = next
            selectedDay = nil
        }
    }

    private func weekTitle(_ days: [CalendarDayInfo]) -> String {
        guard let first = days.first?.date, let last = days.last?.date else { return "" }
        return "\(weekRangeFormatter.string(from: first)) – \(weekRangeFormatter.string(from: last))"
    }

    private func weekdayName(_ date: Date) -> String {
        let f = DateFormatter()
        f.locale = locale
        f.dateFormat = "EE"
        return f.string(from: date).replacingOccurrences(of: ".", with: "")
    }

    private func dayNumber(_ date: Date) -> String {
        let f = DateFormatter()
        f.locale = locale
        f.dateFormat = "d.MM"
        return f.string(from: date)
    }

    private func detailTitle(_ date: Date) -> String {
        let f = DateFormatter()
        f.locale = locale
        f.dateFormat = "EEEE, d MMMM yyyy"
        return f.string(from: date).capitalized
    }
}
