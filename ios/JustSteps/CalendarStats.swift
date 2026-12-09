import Foundation

struct CalendarDayInfo: Equatable, Sendable {
    let date: Date
    let key: String
    let record: DayRecord?
    /// `false` for leading/trailing padding days outside the focused month.
    let isInFocusedMonth: Bool

    var steps: Int { record?.steps ?? 0 }
    var goal: Int? { record.map(\.goal) }
    var hasData: Bool { record != nil }
    var metGoal: Bool {
        guard let record else { return false }
        return record.steps >= max(record.goal, 1)
    }
}

enum CalendarStats {
    /// Seven days Mon→Sun for the week that contains `day`.
    static func weekDays(
        containing day: Date,
        history: [String: DayRecord],
        calendar: Calendar = .current,
        dayKey: (Date) -> String
    ) -> [CalendarDayInfo] {
        var cal = calendar
        cal.firstWeekday = 2 // Monday
        let start = startOfWeek(containing: day, calendar: cal)
        return (0..<7).compactMap { offset -> CalendarDayInfo? in
            guard let date = cal.date(byAdding: .day, value: offset, to: start) else { return nil }
            let key = dayKey(date)
            return CalendarDayInfo(
                date: date,
                key: key,
                record: history[key],
                isInFocusedMonth: true
            )
        }
    }

    static func weekTotal(days: [CalendarDayInfo]) -> Int {
        days.reduce(0) { $0 + $1.steps }
    }

    /// Month grid as a flat list of 35 or 42 cells (Mon-first), including out-of-month padding.
    static func monthGrid(
        containing day: Date,
        history: [String: DayRecord],
        calendar: Calendar = .current,
        dayKey: (Date) -> String
    ) -> [CalendarDayInfo] {
        var cal = calendar
        cal.firstWeekday = 2 // Monday
        let monthStart = cal.date(from: cal.dateComponents([.year, .month], from: day))!
        let gridStart = startOfWeek(containing: monthStart, calendar: cal)

        guard let nextMonth = cal.date(byAdding: .month, value: 1, to: monthStart),
              let monthEnd = cal.date(byAdding: .day, value: -1, to: nextMonth) else {
            return []
        }
        let gridEndWeekStart = startOfWeek(containing: monthEnd, calendar: cal)
        guard let gridEnd = cal.date(byAdding: .day, value: 6, to: gridEndWeekStart) else { return [] }

        var cells: [CalendarDayInfo] = []
        var cursor = gridStart
        while cursor <= gridEnd {
            let key = dayKey(cursor)
            let inMonth = cal.isDate(cursor, equalTo: monthStart, toGranularity: .month)
            cells.append(
                CalendarDayInfo(
                    date: cursor,
                    key: key,
                    record: history[key],
                    isInFocusedMonth: inMonth
                )
            )
            guard let next = cal.date(byAdding: .day, value: 1, to: cursor) else { break }
            cursor = next
        }
        return cells
    }

    static func monthTotal(days: [CalendarDayInfo]) -> Int {
        days.filter(\.isInFocusedMonth).reduce(0) { $0 + $1.steps }
    }

    /// Compact step label, e.g. `8200` → `8.2k` / `8,2k` by locale, `999` → `999`.
    static func compactSteps(_ steps: Int, locale: Locale = .current) -> String {
        if steps < 1_000 { return "\(steps)" }
        let thousands = Double(steps) / 1_000.0
        let formatter = NumberFormatter()
        formatter.locale = locale
        formatter.minimumFractionDigits = 0
        formatter.maximumFractionDigits = 1
        formatter.numberStyle = .decimal
        let trimmed = formatter.string(from: NSNumber(value: thousands)) ?? String(format: "%.1f", thousands)
        return "\(trimmed)k"
    }

    static func startOfWeek(containing day: Date, calendar: Calendar) -> Date {
        var cal = calendar
        cal.firstWeekday = 2
        let startOfDay = cal.startOfDay(for: day)
        let weekday = cal.component(.weekday, from: startOfDay) // 1=Sun … 7=Sat
        let daysFromMonday = (weekday + 5) % 7 // Mon=0 … Sun=6
        return cal.date(byAdding: .day, value: -daysFromMonday, to: startOfDay) ?? startOfDay
    }
}
