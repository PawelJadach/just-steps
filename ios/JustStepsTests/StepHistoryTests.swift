import XCTest
@testable import JustSteps

final class StepHistoryTests: XCTestCase {
    private var calendar: Calendar!
    private let formatter: DateFormatter = {
        let f = DateFormatter()
        f.calendar = Calendar(identifier: .gregorian)
        f.locale = Locale(identifier: "en_US_POSIX")
        f.timeZone = TimeZone(secondsFromGMT: 0)
        f.dateFormat = "yyyy-MM-dd"
        return f
    }()

    override func setUp() {
        super.setUp()
        var cal = Calendar(identifier: .gregorian)
        cal.timeZone = TimeZone(secondsFromGMT: 0)!
        calendar = cal
    }

    private func date(_ key: String, hour: Int = 0, minute: Int = 0) -> Date {
        var comps = DateComponents()
        let parts = key.split(separator: "-").map { Int($0)! }
        comps.year = parts[0]
        comps.month = parts[1]
        comps.day = parts[2]
        comps.hour = hour
        comps.minute = minute
        return calendar.date(from: comps)!
    }

    private func key(_ date: Date) -> String {
        formatter.string(from: date)
    }

    func testDayWindowsUseLocalMidnightAndNowForToday() {
        let now = date("2026-12-08", hour: 15, minute: 30)
        let windows = StepHistory.dayWindows(dayCount: 7, calendar: calendar, now: now, dayKey: key)
        XCTAssertEqual(windows.count, 7)
        XCTAssertEqual(windows[0].key, "2026-12-08")
        XCTAssertEqual(windows[0].from, date("2026-12-08"))
        XCTAssertEqual(windows[0].to, now)
        XCTAssertEqual(windows[1].key, "2026-12-07")
        XCTAssertEqual(windows[1].from, date("2026-12-07"))
        XCTAssertEqual(windows[1].to, date("2026-12-08"))
        XCTAssertEqual(windows[6].key, "2026-12-02")
    }

    func testUpsertPreservesExistingGoal() {
        let history = ["2026-12-07": DayRecord(steps: 100, goal: 7_000)]
        let next = StepHistory.upserting(history, dayKey: "2026-12-07", steps: 9_500, fallbackGoal: 12_000)
        XCTAssertEqual(next["2026-12-07"]?.steps, 9_500)
        XCTAssertEqual(next["2026-12-07"]?.goal, 7_000)
    }

    func testUpsertUsesFallbackGoalWhenMissing() {
        let next = StepHistory.upserting([:], dayKey: "2026-12-08", steps: 1_000, fallbackGoal: 10_000)
        XCTAssertEqual(next["2026-12-08"]?.goal, 10_000)
    }

    func testSettingGoalUpdatesTodayOnly() {
        var history: [String: DayRecord] = [
            "2026-12-07": DayRecord(steps: 8_000, goal: 10_000),
            "2026-12-08": DayRecord(steps: 500, goal: 10_000),
        ]
        history = StepHistory.settingGoal(history, dayKey: "2026-12-08", goal: 12_000, steps: 500)
        XCTAssertEqual(history["2026-12-08"]?.goal, 12_000)
        XCTAssertEqual(history["2026-12-07"]?.goal, 10_000)
    }

    func testGoalStreakUsesLocalDayKeysAcrossMidnightWindows() {
        let today = date("2026-12-08", hour: 9)
        let history = [
            "2026-12-06": DayRecord(steps: 10_000, goal: 10_000),
            "2026-12-07": DayRecord(steps: 11_000, goal: 10_000),
            "2026-12-08": DayRecord(steps: 2_000, goal: 10_000),
        ]
        // Today unmet → streak from yesterday still counts.
        XCTAssertEqual(
            StepStats.goalStreak(history: history, calendar: calendar, today: today, dayKey: key),
            2
        )
    }
}
