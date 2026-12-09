import Combine
import CoreMotion
import Foundation
import WidgetKit

/// Tracks today's step count via CMPedometer when available; otherwise a local mock.
/// Persists daily goal, last known count, and a per-day history (steps + goal) in UserDefaults,
/// and mirrors today's count into the App Group for the home-screen widget.
///
/// On launch and every foreground, queries the last 7 local calendar days from the pedometer
/// so days the app was not opened still get real totals (CMPedometer retains them).
@MainActor
final class StepStore: ObservableObject {
    nonisolated static let minGoal = 1_000
    nonisolated static let maxGoal = 100_000
    nonisolated static let defaultGoal = 10_000

    @Published private(set) var todaySteps: Int = 0
    @Published private(set) var history: [String: DayRecord] = [:]
    @Published private(set) var dailyGoal: Int = StepStore.defaultGoal
    @Published private(set) var isMock: Bool = false
    @Published private(set) var statusLabel: String = String(localized: "status_loading")
    @Published private(set) var healthImportBusy = false
    @Published private(set) var healthImportMessage: String?
    @Published private(set) var healthImportSucceeded = false

    private let pedometer = CMPedometer()
    private let healthProvider: HealthStepsProviding
    private let defaults = UserDefaults.standard
    private let countKey = "juststeps.lastCount"
    private let dayKey = "juststeps.lastDay"
    private let goalKey = "juststeps.dailyGoal"
    private let historyKey = "juststeps.dayHistory"
    private var isLoading = false
    private var didStartLiveUpdates = false
    private var isSilentHealthRunning = false

    init(healthProvider: HealthStepsProviding = HealthKitStepsProvider()) {
        self.healthProvider = healthProvider
    }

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
        onForeground()
    }

    /// Call on every scene activation so history stays filled when the app returns.
    func onForeground() {
        if CMPedometer.isStepCountingAvailable() {
            isMock = false
            statusLabel = String(localized: "status_pedometer")
            refreshLastSevenDaysFromPedometer()
            startLiveUpdatesIfNeeded()
        } else {
            startMockIfNeeded()
        }
        Task { await refreshHealthSilentlyIfAllowed() }
    }

    /// Manual import from Settings: request read access, then pull up to 365 past days.
    func importStepsFromHealth(dayCount: Int = 365) async -> HealthImportOutcome {
        guard healthProvider.isAvailable else {
            let outcome = HealthImportOutcome.unavailable
            healthImportMessage = message(for: outcome)
            return outcome
        }
        healthImportBusy = true
        healthImportSucceeded = false
        healthImportMessage = String(localized: "health_importing")
        defer { healthImportBusy = false }

        let granted = await healthProvider.requestReadAccess()
        guard granted else {
            let outcome = HealthImportOutcome.denied
            healthImportMessage = message(for: outcome)
            return outcome
        }

        return await runHealthImport(dayCount: dayCount, announce: true)
    }

    private func refreshHealthSilentlyIfAllowed() async {
        guard healthProvider.isAvailable, healthProvider.hasReadAccess else { return }
        guard !isSilentHealthRunning, !healthImportBusy else { return }
        isSilentHealthRunning = true
        defer { isSilentHealthRunning = false }
        _ = await runHealthImport(dayCount: 14, announce: false)
    }

    private func runHealthImport(dayCount: Int, announce: Bool) async -> HealthImportOutcome {
        do {
            let totals = try await healthProvider.dailyStepTotals(
                dayCount: dayCount,
                calendar: .current,
                now: Date(),
                dayKey: dayKey(for:)
            )
            let pastOnly = totals.filter { $0.dayKey != todayKey }
            if pastOnly.isEmpty {
                let outcome = HealthImportOutcome.noData
                if announce { healthImportMessage = message(for: outcome) }
                return outcome
            }
            let merged = HealthStepsImport.merging(
                history: history,
                healthDays: totals,
                todayKey: todayKey,
                fallbackGoal: dailyGoal
            )
            history = merged.history
            saveHistory()
            let outcome = HealthImportOutcome.imported(days: merged.importedDayCount)
            if announce { healthImportMessage = message(for: outcome) }
            return outcome
        } catch {
            let outcome = HealthImportOutcome.failed(message: error.localizedDescription)
            if announce { healthImportMessage = message(for: outcome) }
            return outcome
        }
    }

    private func message(for outcome: HealthImportOutcome) -> String {
        switch outcome {
        case .imported(let days):
            healthImportSucceeded = true
            return String(localized: "health_imported \(days)")
        case .denied:
            healthImportSucceeded = false
            return String(localized: "health_denied")
        case .unavailable:
            healthImportSucceeded = false
            return String(localized: "health_unavailable")
        case .noData:
            healthImportSucceeded = false
            return String(localized: "health_no_data")
        case .failed(let message):
            healthImportSucceeded = false
            return String(localized: "health_failed \(message)")
        }
    }

    func addMockSteps(_ delta: Int) {
        guard isMock else { return }
        todaySteps = max(0, todaySteps + delta)
        persistToday(todaySteps)
        statusLabel = String(localized: "status_mock_saved")
    }

    func setDailyGoal(_ value: Int) {
        let clamped = Self.clampGoal(value)
        guard clamped != dailyGoal else { return }
        dailyGoal = clamped
        defaults.set(clamped, forKey: goalKey)
        if !isLoading {
            history = StepHistory.settingGoal(
                history,
                dayKey: todayKey,
                goal: clamped,
                steps: todaySteps
            )
            saveHistory()
            mirrorToAppGroup(todaySteps)
        }
    }

    var goalStreakDays: Int {
        StepStats.goalStreak(history: history, dayKey: dayKey(for:))
    }

    var longestGoalStreakDays: Int {
        StepStats.longestGoalStreak(history: history, dayKey: dayKey(for:))
    }

    nonisolated static func clampGoal(_ value: Int) -> Int {
        min(maxGoal, max(minGoal, value))
    }

    /// `true` when `value` is an allowed daily goal (inclusive range).
    nonisolated static func isValidGoal(_ value: Int) -> Bool {
        value >= minGoal && value <= maxGoal
    }

    // MARK: - Pedometer

    private func startMockIfNeeded() {
        isMock = true
        statusLabel = String(localized: "status_mock")
        if todaySteps == 0 {
            todaySteps = 7_524
            persistToday(todaySteps)
        }
    }

    private func startLiveUpdatesIfNeeded() {
        guard !didStartLiveUpdates else { return }
        didStartLiveUpdates = true
        let startOfDay = Calendar.current.startOfDay(for: Date())
        pedometer.startUpdates(from: startOfDay) { [weak self] data, error in
            Task { @MainActor in
                guard let self else { return }
                if let error {
                    self.statusLabel = String(localized: "status_pedometer_error \(error.localizedDescription)")
                    self.isMock = true
                    return
                }
                let count = data?.numberOfSteps.intValue ?? 0
                self.todaySteps = count
                self.persistToday(count)
            }
        }
    }

    private func refreshLastSevenDaysFromPedometer() {
        let windows = StepHistory.dayWindows(dayCount: 7, dayKey: dayKey(for:))
        for (index, window) in windows.enumerated() {
            let isToday = index == 0
            pedometer.queryPedometerData(from: window.from, to: window.to) { [weak self] data, error in
                Task { @MainActor in
                    guard let self else { return }
                    if error != nil { return }
                    let count = data?.numberOfSteps.intValue ?? 0
                    self.history = StepHistory.upserting(
                        self.history,
                        dayKey: window.key,
                        steps: count,
                        fallbackGoal: self.dailyGoal
                    )
                    self.saveHistory()
                    if isToday {
                        self.todaySteps = count
                        self.defaults.set(count, forKey: self.countKey)
                        self.defaults.set(self.todayKey, forKey: self.dayKey)
                        self.mirrorToAppGroup(count)
                    }
                }
            }
        }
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
        persistToday(todaySteps)
    }

    private func persistToday(_ count: Int) {
        defaults.set(count, forKey: countKey)
        defaults.set(todayKey, forKey: dayKey)
        history = StepHistory.upserting(
            history,
            dayKey: todayKey,
            steps: count,
            fallbackGoal: dailyGoal
        )
        saveHistory()
        mirrorToAppGroup(count)
    }

    private func saveHistory() {
        if let data = try? JSONEncoder().encode(history) {
            defaults.set(data, forKey: historyKey)
        }
    }

    private func mirrorToAppGroup(_ count: Int) {
        StepSharedStore.saveTodayCount(count)
        WidgetCenter.shared.reloadTimelines(ofKind: StepSharedStore.widgetKind)
    }
}
