import Foundation

struct DayRecord: Codable, Equatable, Sendable {
    var steps: Int
    var goal: Int
}

enum StepStats {
    /// Consecutive days with any steps (`> 0`), counting back from `today`.
    /// If today has no steps yet, the streak continues from yesterday.
    static func activityStreak(
        history: [String: DayRecord],
        calendar: Calendar = .current,
        today: Date = Date(),
        dayKey: (Date) -> String
    ) -> Int {
        consecutiveDays(
            history: history,
            calendar: calendar,
            today: today,
            dayKey: dayKey,
            includeTodayIf: { $0.steps > 0 },
            continues: { $0.steps > 0 }
        )
    }

    /// Consecutive days where steps met that day's stored goal.
    /// If today's goal is not reached yet, the streak continues from yesterday
    /// (today does not break it).
    static func goalStreak(
        history: [String: DayRecord],
        calendar: Calendar = .current,
        today: Date = Date(),
        dayKey: (Date) -> String
    ) -> Int {
        consecutiveDays(
            history: history,
            calendar: calendar,
            today: today,
            dayKey: dayKey,
            includeTodayIf: { $0.steps >= max($0.goal, 1) },
            continues: { $0.steps >= max($0.goal, 1) }
        )
    }

    /// Last 7 calendar days ending at `today` (oldest → newest).
    static func lastSevenDays(
        history: [String: DayRecord],
        calendar: Calendar = .current,
        today: Date = Date(),
        dayKey: (Date) -> String
    ) -> [(key: String, date: Date, steps: Int)] {
        (0..<7).reversed().compactMap { offset -> (String, Date, Int)? in
            guard let date = calendar.date(byAdding: .day, value: -offset, to: calendar.startOfDay(for: today)) else {
                return nil
            }
            let key = dayKey(date)
            return (key, date, history[key]?.steps ?? 0)
        }
    }

    static func averageStepsPerDay(in days: [(key: String, date: Date, steps: Int)]) -> Int {
        let withSteps = days.filter { $0.steps > 0 }
        guard !withSteps.isEmpty else { return 0 }
        let total = withSteps.reduce(0) { $0 + $1.steps }
        return Int((Double(total) / Double(withSteps.count)).rounded())
    }

    static func bestDay(in days: [(key: String, date: Date, steps: Int)]) -> (key: String, date: Date, steps: Int)? {
        days.filter { $0.steps > 0 }.max(by: { $0.steps < $1.steps })
    }

    static func totalSteps(in days: [(key: String, date: Date, steps: Int)]) -> Int {
        days.reduce(0) { $0 + $1.steps }
    }

    static func hasAnyHistory(_ history: [String: DayRecord]) -> Bool {
        history.values.contains { $0.steps > 0 }
    }

    // MARK: - Private

    private static func consecutiveDays(
        history: [String: DayRecord],
        calendar: Calendar,
        today: Date,
        dayKey: (Date) -> String,
        includeTodayIf: (DayRecord) -> Bool,
        continues: (DayRecord) -> Bool
    ) -> Int {
        let startOfToday = calendar.startOfDay(for: today)
        let todayRecord = history[dayKey(startOfToday)]
        let startDate: Date
        if let todayRecord, includeTodayIf(todayRecord) {
            startDate = startOfToday
        } else if let yesterday = calendar.date(byAdding: .day, value: -1, to: startOfToday) {
            startDate = yesterday
        } else {
            return 0
        }

        var streak = 0
        var cursor = startDate
        while true {
            let key = dayKey(cursor)
            guard let record = history[key], continues(record) else { break }
            streak += 1
            guard let previous = calendar.date(byAdding: .day, value: -1, to: cursor) else { break }
            cursor = previous
        }
        return streak
    }
}
