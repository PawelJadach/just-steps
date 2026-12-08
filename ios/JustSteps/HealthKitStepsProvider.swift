import Foundation
import HealthKit

/// Read-only HealthKit step provider. Never requests write access.
final class HealthKitStepsProvider: HealthStepsProviding {
    private let store = HKHealthStore()
    private let defaults: UserDefaults
    private let accessKey = "juststeps.healthReadAccessGranted"

    private var stepType: HKQuantityType {
        HKQuantityType.quantityType(forIdentifier: .stepCount)!
    }

    init(defaults: UserDefaults = .standard) {
        self.defaults = defaults
    }

    var isAvailable: Bool {
        HKHealthStore.isHealthDataAvailable()
    }

    var hasReadAccess: Bool {
        defaults.bool(forKey: accessKey)
    }

    func requestReadAccess() async -> Bool {
        guard isAvailable else { return false }
        do {
            try await store.requestAuthorization(toShare: [], read: [stepType])
            // Read authorization is opaque; treat a successful prompt as granted and verify with a probe query later.
            defaults.set(true, forKey: accessKey)
            return true
        } catch {
            defaults.set(false, forKey: accessKey)
            return false
        }
    }

    func dailyStepTotals(
        dayCount: Int,
        calendar: Calendar = .current,
        now: Date = Date(),
        dayKey: @escaping (Date) -> String
    ) async throws -> [HealthDayTotal] {
        guard dayCount > 0 else { return [] }
        guard isAvailable else { return [] }

        let startOfToday = calendar.startOfDay(for: now)
        guard let start = calendar.date(byAdding: .day, value: -(dayCount - 1), to: startOfToday) else {
            return []
        }

        let predicate = HKQuery.predicateForSamples(
            withStart: start,
            end: now,
            options: .strictStartDate
        )
        let keyForDay = dayKey

        return try await withCheckedThrowingContinuation { continuation in
            let query = HKStatisticsCollectionQuery(
                quantityType: stepType,
                quantitySamplePredicate: predicate,
                options: .cumulativeSum,
                anchorDate: startOfToday,
                intervalComponents: DateComponents(day: 1)
            )

            query.initialResultsHandler = { _, collection, error in
                if let error {
                    continuation.resume(throwing: error)
                    return
                }
                guard let collection else {
                    continuation.resume(returning: [])
                    return
                }

                var totals: [HealthDayTotal] = []
                collection.enumerateStatistics(from: start, to: now) { stats, _ in
                    let key = keyForDay(stats.startDate)
                    if let sum = stats.sumQuantity() {
                        let steps = Int(sum.doubleValue(for: .count()))
                        totals.append(HealthDayTotal(dayKey: key, steps: max(0, steps)))
                    }
                }
                continuation.resume(returning: totals)
            }

            store.execute(query)
        }
    }

    func revokePersistedAccessFlag() {
        defaults.set(false, forKey: accessKey)
    }
}
