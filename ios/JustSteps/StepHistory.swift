import Foundation

enum StepHistory {
    /// Upserts a day's step total. Keeps an existing stored goal; otherwise uses `fallbackGoal`.
    static func upserting(
        _ history: [String: DayRecord],
        dayKey: String,
        steps: Int,
        fallbackGoal: Int
    ) -> [String: DayRecord] {
        var next = history
        let goal = next[dayKey]?.goal ?? max(fallbackGoal, 1)
        next[dayKey] = DayRecord(steps: max(0, steps), goal: goal)
        return next
    }

    /// Forces today's goal (e.g. after the user changes the setting) while keeping steps.
    static func settingGoal(
        _ history: [String: DayRecord],
        dayKey: String,
        goal: Int,
        steps: Int
    ) -> [String: DayRecord] {
        var next = history
        next[dayKey] = DayRecord(steps: max(0, steps), goal: max(goal, 1))
        return next
    }

    /// Local-midnight windows for the last `dayCount` calendar days ending at `now`.
    /// Each window is `[startOfDay, end)` — for today `end` is `now`; for past days it is the next midnight.
    static func dayWindows(
        dayCount: Int = 7,
        calendar: Calendar = .current,
        now: Date = Date(),
        dayKey: (Date) -> String
    ) -> [(key: String, from: Date, to: Date)] {
        let startOfToday = calendar.startOfDay(for: now)
        return (0..<dayCount).compactMap { offset -> (String, Date, Date)? in
            guard let from = calendar.date(byAdding: .day, value: -offset, to: startOfToday) else {
                return nil
            }
            let to: Date
            if offset == 0 {
                to = now
            } else if let next = calendar.date(byAdding: .day, value: 1, to: from) {
                to = next
            } else {
                return nil
            }
            return (dayKey(from), from, to)
        }
    }
}
