import Foundation

struct HealthDayTotal: Equatable, Sendable {
    let dayKey: String
    let steps: Int
}

enum HealthImportOutcome: Equatable, Sendable {
    case imported(days: Int)
    case denied
    case unavailable
    case noData
    case failed(message: String)
}

enum HealthStepsImport {
    /// Merges Health daily totals into history.
    /// Past days: Health replaces the step count (never adds); keeps each day's stored goal
    /// or `fallbackGoal` when the day is new. Today is left unchanged (pedometer-owned).
    static func merging(
        history: [String: DayRecord],
        healthDays: [HealthDayTotal],
        todayKey: String,
        fallbackGoal: Int
    ) -> (history: [String: DayRecord], importedDayCount: Int) {
        var next = history
        var imported = 0
        let goalFallback = max(fallbackGoal, 1)

        for day in healthDays {
            if day.dayKey == todayKey { continue }
            let goal = next[day.dayKey]?.goal ?? goalFallback
            next[day.dayKey] = DayRecord(steps: max(0, day.steps), goal: goal)
            imported += 1
        }
        return (next, imported)
    }
}

protocol HealthStepsProviding: AnyObject {
    var isAvailable: Bool { get }
    /// Persist / recall whether the user has granted read access for silent refresh.
    var hasReadAccess: Bool { get }
    func requestReadAccess() async -> Bool
    /// Day-bucketed step totals ending at `now`, local calendar, local-midnight anchor.
    func dailyStepTotals(
        dayCount: Int,
        calendar: Calendar,
        now: Date,
        dayKey: @escaping (Date) -> String
    ) async throws -> [HealthDayTotal]
}
