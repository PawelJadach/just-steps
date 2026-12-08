import Foundation

/// App Group mirror of today's step count for WidgetKit.
/// The host app remains the source of truth (UserDefaults + day history);
/// it writes here on every persist so the extension can read without sharing the full history blob.
enum StepSharedStore {
    static let appGroupID = "group.com.paweljadach.juststeps"
    static let countKey = "juststeps.lastCount"
    static let dayKey = "juststeps.lastDay"
    static let widgetKind = "JustStepsWidget"

    private static var dayFormatter: DateFormatter {
        let f = DateFormatter()
        f.calendar = Calendar.current
        f.locale = Locale(identifier: "en_US_POSIX")
        f.dateFormat = "yyyy-MM-dd"
        return f
    }

    static var todayKey: String { dayFormatter.string(from: Date()) }

    static var defaults: UserDefaults {
        UserDefaults(suiteName: appGroupID) ?? .standard
    }

    static func loadTodayCount() -> Int {
        let defaults = defaults
        guard defaults.string(forKey: dayKey) == todayKey else { return 0 }
        return defaults.integer(forKey: countKey)
    }

    static func saveTodayCount(_ count: Int) {
        let defaults = defaults
        defaults.set(count, forKey: countKey)
        defaults.set(todayKey, forKey: dayKey)
    }
}
