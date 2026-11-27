import Combine
import CoreMotion
import Foundation

/// Tracks today's step count via CMPedometer when available; otherwise a local mock.
/// Persists last known count + day key in UserDefaults.
@MainActor
final class StepStore: ObservableObject {
    @Published private(set) var todaySteps: Int = 0
    @Published private(set) var isMock: Bool = false
    @Published private(set) var statusLabel: String = "Ładowanie…"

    private let pedometer = CMPedometer()
    private let defaults = UserDefaults.standard
    private let countKey = "juststeps.lastCount"
    private let dayKey = "juststeps.lastDay"

    private var dayFormatter: DateFormatter {
        let f = DateFormatter()
        f.calendar = Calendar.current
        f.locale = Locale(identifier: "en_US_POSIX")
        f.dateFormat = "yyyy-MM-dd"
        return f
    }

    private var todayKey: String { dayFormatter.string(from: Date()) }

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

    private func loadPersisted() {
        let savedDay = defaults.string(forKey: dayKey)
        if savedDay == todayKey {
            todaySteps = defaults.integer(forKey: countKey)
        } else {
            todaySteps = 0
            persist(0)
        }
    }

    private func persist(_ count: Int) {
        defaults.set(count, forKey: countKey)
        defaults.set(todayKey, forKey: dayKey)
    }
}
