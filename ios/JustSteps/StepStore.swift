import Combine
import CoreMotion
import Foundation
import WidgetKit

/// Tracks today's step count via CMPedometer when available; otherwise a local mock.
/// Persists daily goal, last known count, and a per-day history (steps + goal) in UserDefaults,
/// and mirrors today's count into the App Group for the home-screen widget.
@MainActor
final class StepStore: ObservableObject {
    static let minGoal = 1_000
    static let maxGoal = 50_000
    static let goalStep = 500
    static let defaultGoal = 10_000

    @Published private(set) var todaySteps: Int = 0
    @Published private(set) var history: [String: DayRecord] = [:]
    @Published private(set) var dailyGoal: Int = StepStore.defaultGoal
    @Published private(set) var isMock: Bool = false
    @Published private(set) var statusLabel: String = "Ładowanie…"

    private let pedometer = CMPedometer()
    private let defaults = UserDefaults.standard
    private let countKey = "juststeps.lastCount"
    private let dayKey = "juststeps.lastDay"
    private let goalKey = "juststeps.dailyGoal"
    private let historyKey = "juststeps.dayHistory"
    private var isLoading = false

    private var dayFormatter: DateFormatter {
        let f = DateFormatter()
        f.calendar = Calendar.current
        f.locale = Locale(identifier: "en_US_POSIX")
        f.dateFormat = "yyyy-MM-dd"
        return f
    }

    var todayKey: String { dayFormatter.string(from: Date()) }

    func dayKey(for date: Date) -> String {
        dayFormatter.string(from: date)
    }

    func start() {
        loadPersisted()

        guard CMPedometer.isStepCountingAvailable() else {
            isMock = true
            statusLabel = "Brak pedometru — tryb demo/mock"
            if todaySteps == 0 {
                todaySteps = 7_524
                persist(todaySteps)
            }
            return
        }

        isMock = false
        statusLabel = "Pedometr (Core Motion)"
        let startOfDay = Calendar.current.startOfDay(for: Date())
        pedometer.startUpdates(from: startOfDay) { [weak self] data, error in
            Task { @MainActor in
                guard let self else { return }
                if let error {
                    self.statusLabel = "Błąd pedometru: \(error.localizedDescription)"
                    self.isMock = true
                    return
                }
                let count = data?.numberOfSteps.intValue ?? 0
                self.todaySteps = count
                self.persist(count)
            }
        }
    }

    func addMockSteps(_ delta: Int) {
        guard isMock else { return }
        todaySteps = max(0, todaySteps + delta)
        persist(todaySteps)
        statusLabel = "Tryb demo/mock — zapis lokalny"
    }

    func setDailyGoal(_ value: Int) {
        let clamped = Self.clampGoal(value)
        guard clamped != dailyGoal else { return }
        dailyGoal = clamped
        defaults.set(clamped, forKey: goalKey)
        if !isLoading {
            writeTodayIntoHistory()
            mirrorToAppGroup(todaySteps)
        }
    }

    var goalStreakDays: Int {
        StepStats.goalStreak(history: history, dayKey: dayKey(for:))
    }

    var activityStreakDays: Int {
        StepStats.activityStreak(history: history, dayKey: dayKey(for:))
    }

    static func clampGoal(_ value: Int) -> Int {
        let stepped = Int((Double(value) / Double(goalStep)).rounded()) * goalStep
        return min(maxGoal, max(minGoal, stepped))
    }

    // MARK: - Persistence

    private func loadPersisted() {
        isLoading = true
        defer { isLoading = false }

        let savedGoal = defaults.object(forKey: goalKey) as? Int
        dailyGoal = Self.clampGoal(savedGoal ?? Self.defaultGoal)
        defaults.set(dailyGoal, forKey: goalKey)

        if let data = defaults.data(forKey: historyKey),
           let decoded = try? JSONDecoder().decode([String: DayRecord].self, from: data) {
            history = decoded
        } else {
            history = [:]
        }

        let savedDay = defaults.string(forKey: dayKey)
        if savedDay == todayKey {
            todaySteps = defaults.integer(forKey: countKey)
        } else {
            todaySteps = 0
        }
        persist(todaySteps)
    }

    private func persist(_ count: Int) {
        defaults.set(count, forKey: countKey)
        defaults.set(todayKey, forKey: dayKey)
        writeTodayIntoHistory(steps: count)
        mirrorToAppGroup(count)
    }

    private func writeTodayIntoHistory(steps: Int? = nil) {
        let count = steps ?? todaySteps
        history[todayKey] = DayRecord(steps: count, goal: dailyGoal)
        if let data = try? JSONEncoder().encode(history) {
            defaults.set(data, forKey: historyKey)
        }
    }

    private func mirrorToAppGroup(_ count: Int) {
        StepSharedStore.saveTodayCount(count)
        WidgetCenter.shared.reloadTimelines(ofKind: StepSharedStore.widgetKind)
    }
}
