import XCTest
@testable import JustSteps

final class FakeHealthStepsProvider: HealthStepsProviding {
    var isAvailable: Bool = true
    var hasReadAccess: Bool = false
    var grantAccess: Bool = true
    var totals: [HealthDayTotal] = []
    var error: Error?
    var requestCallCount = 0
    var queryCallCount = 0
    var lastDayCount: Int?

    func requestReadAccess() async -> Bool {
        requestCallCount += 1
        hasReadAccess = grantAccess
        return grantAccess
    }

    func dailyStepTotals(
        dayCount: Int,
        calendar: Calendar,
        now: Date,
        dayKey: @escaping (Date) -> String
    ) async throws -> [HealthDayTotal] {
        queryCallCount += 1
        lastDayCount = dayCount
        if let error { throw error }
        return totals
    }
}

final class HealthStepsImportTests: XCTestCase {
    func testMergeReplacesPastDaysKeepsGoalsSkipsToday() {
        let history: [String: DayRecord] = [
            "2026-12-06": DayRecord(steps: 1_000, goal: 7_000),
            "2026-12-07": DayRecord(steps: 2_000, goal: 8_000),
            "2026-12-08": DayRecord(steps: 500, goal: 10_000),
        ]
        let health = [
            HealthDayTotal(dayKey: "2026-12-06", steps: 9_000),
            HealthDayTotal(dayKey: "2026-12-07", steps: 11_000),
            HealthDayTotal(dayKey: "2026-12-08", steps: 99_999), // today — ignore
            HealthDayTotal(dayKey: "2026-12-05", steps: 4_000), // new day
        ]

        let result = HealthStepsImport.merging(
            history: history,
            healthDays: health,
            todayKey: "2026-12-08",
            fallbackGoal: 12_000
        )

        XCTAssertEqual(result.importedDayCount, 3)
        XCTAssertEqual(result.history["2026-12-06"]?.steps, 9_000)
        XCTAssertEqual(result.history["2026-12-06"]?.goal, 7_000)
        XCTAssertEqual(result.history["2026-12-07"]?.steps, 11_000)
        XCTAssertEqual(result.history["2026-12-07"]?.goal, 8_000)
        // Today unchanged (pedometer).
        XCTAssertEqual(result.history["2026-12-08"]?.steps, 500)
        XCTAssertEqual(result.history["2026-12-08"]?.goal, 10_000)
        // New past day uses fallback goal.
        XCTAssertEqual(result.history["2026-12-05"]?.steps, 4_000)
        XCTAssertEqual(result.history["2026-12-05"]?.goal, 12_000)
    }

    func testMergeNeverAddsToExistingSteps() {
        let history = ["2026-12-07": DayRecord(steps: 5_000, goal: 10_000)]
        let result = HealthStepsImport.merging(
            history: history,
            healthDays: [HealthDayTotal(dayKey: "2026-12-07", steps: 3_000)],
            todayKey: "2026-12-08",
            fallbackGoal: 10_000
        )
        XCTAssertEqual(result.history["2026-12-07"]?.steps, 3_000)
        XCTAssertNotEqual(result.history["2026-12-07"]?.steps, 8_000)
    }

    func testFakeProviderRequestAndQueryWireUp() async throws {
        let fake = FakeHealthStepsProvider()
        fake.totals = [HealthDayTotal(dayKey: "2026-12-07", steps: 1_234)]
        let granted = await fake.requestReadAccess()
        XCTAssertTrue(granted)
        XCTAssertEqual(fake.requestCallCount, 1)
        XCTAssertTrue(fake.hasReadAccess)

        let totals = try await fake.dailyStepTotals(
            dayCount: 14,
            calendar: .current,
            now: Date(),
            dayKey: { _ in "ignored" }
        )
        XCTAssertEqual(fake.lastDayCount, 14)
        XCTAssertEqual(totals, [HealthDayTotal(dayKey: "2026-12-07", steps: 1_234)])
    }
}
