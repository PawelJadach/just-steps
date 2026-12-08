import CoreMotion
import Foundation

/// App Group mirror of today's step count for WidgetKit.
/// The host app remains the source of truth for full day history;
/// both the app and the widget write today's count here so the home-screen
/// widget can refresh without opening the app.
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

    /// Same math as the app's pedometer path: `CMPedometer.queryPedometerData`
    /// from local midnight to `now`, using `numberOfSteps.intValue`.
    /// Falls back to the App Group value when Core Motion is unavailable or errors.
    /// On success, writes the result back to the App Group.
    static func fetchTodayStepsFromPedometer(
        now: Date = Date(),
        calendar: Calendar = .current,
        completion: @escaping (Int) -> Void
    ) {
        let fallback = loadTodayCount()
        guard CMPedometer.isStepCountingAvailable() else {
            completion(fallback)
            return
        }

        let startOfDay = calendar.startOfDay(for: now)
        CMPedometer().queryPedometerData(from: startOfDay, to: now) { data, error in
            if error != nil || data == nil {
                completion(fallback)
                return
            }
            let count = data!.numberOfSteps.intValue
            saveTodayCount(count)
            completion(count)
        }
    }
}
