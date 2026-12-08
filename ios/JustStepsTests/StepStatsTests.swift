import XCTest
@testable import JustSteps

final class StepStatsTests: XCTestCase {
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

    private func date(_ key: String) -> Date {
        formatter.date(from: key)!
    }

    private func key(_ date: Date) -> String {
        formatter.string(from: date)
    }

    private func record(_ steps: Int, goal: Int = 10_000) -> DayRecord {
        DayRecord(steps: steps, goal: goal)
    }

    func testGoalStreakIncludesTodayWhenMet() {
        let today = date("2026-03-10")
        let history = [
            "2026-03-08": record(10_000),
            "2026-03-09": record(12_000),
            "2026-03-10": record(10_500),
        ]
        let streak = StepStats.goalStreak(history: history, calendar: calendar, today: today, dayKey: key)
        XCTAssertEqual(streak, 3)
    }

    func testGoalStreakSkipsTodayWhenNotMet() {
        let today = date("2026-03-10")
        let history = [
            "2026-03-08": record(10_000),
            "2026-03-09": record(11_000),
            "2026-03-10": record(2_000),
        ]
        let streak = StepStats.goalStreak(history: history, calendar: calendar, today: today, dayKey: key)
        XCTAssertEqual(streak, 2)
    }

    func testGoalStreakZeroWhenEmpty() {
        let today = date("2026-03-10")
        let streak = StepStats.goalStreak(history: [:], calendar: calendar, today: today, dayKey: key)
        XCTAssertEqual(streak, 0)
    }

    func testGoalStreakUsesStoredGoalPerDay() {
        let today = date("2026-03-10")
        let history = [
            "2026-03-09": record(8_000, goal: 7_000),
            "2026-03-10": record(9_000, goal: 15_000),
        ]
        // Today not met (uses stored 15k); yesterday met its own 7k goal.
        let streak = StepStats.goalStreak(history: history, calendar: calendar, today: today, dayKey: key)
        XCTAssertEqual(streak, 1)
    }

    func testLongestGoalStreakFindsBestRun() {
        let history = [
            "2026-03-01": record(10_000),
            "2026-03-02": record(11_000),
            "2026-03-03": record(12_000),
            "2026-03-04": record(1_000), // break
            "2026-03-05": record(10_000),
            "2026-03-06": record(10_000),
        ]
        let longest = StepStats.longestGoalStreak(history: history, calendar: calendar, dayKey: key)
        XCTAssertEqual(longest, 3)
    }

    func testLongestGoalStreakZeroWhenNoneMet() {
        let history = [
            "2026-03-01": record(100),
            "2026-03-02": record(200),
        ]
        XCTAssertEqual(StepStats.longestGoalStreak(history: history, calendar: calendar, dayKey: key), 0)
    }

    func testClampGoalRange() {
        XCTAssertEqual(StepStore.clampGoal(500), 1_000)
        XCTAssertEqual(StepStore.clampGoal(50_000), 50_000)
        XCTAssertEqual(StepStore.clampGoal(100_000), 100_000)
        XCTAssertEqual(StepStore.clampGoal(150_000), 100_000)
        XCTAssertTrue(StepStore.isValidGoal(1_000))
        XCTAssertTrue(StepStore.isValidGoal(100_000))
        XCTAssertFalse(StepStore.isValidGoal(999))
        XCTAssertFalse(StepStore.isValidGoal(100_001))
    }

    func testWeekTotalsAndAverageIgnoreEmptyDaysInAverage() {
        let today = date("2026-03-10")
        let history = [
            "2026-03-08": record(3_000),
            "2026-03-09": record(5_000),
            "2026-03-10": record(4_000),
        ]
        let week = StepStats.lastSevenDays(history: history, calendar: calendar, today: today, dayKey: key)
        XCTAssertEqual(week.count, 7)
        XCTAssertEqual(StepStats.totalSteps(in: week), 12_000)
        XCTAssertEqual(StepStats.averageStepsPerDay(in: week), 4_000)
        XCTAssertEqual(StepStats.bestDay(in: week)?.steps, 5_000)
        XCTAssertTrue(StepStats.hasAnyHistory(history))
        XCTAssertFalse(StepStats.hasAnyHistory([:]))
    }
}
