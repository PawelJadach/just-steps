import XCTest
@testable import JustSteps

final class CalendarStatsTests: XCTestCase {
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
        cal.firstWeekday = 2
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

    func testStartOfWeekIsMonday() {
        // 2026-03-11 is Wednesday
        let start = CalendarStats.startOfWeek(containing: date("2026-03-11"), calendar: calendar)
        XCTAssertEqual(key(start), "2026-03-09") // Monday
    }

    func testWeekDaysAreSevenMondayToSunday() {
        let history = [
            "2026-03-09": record(1_000),
            "2026-03-11": record(12_000),
            "2026-03-15": record(500),
        ]
        let days = CalendarStats.weekDays(
            containing: date("2026-03-11"),
            history: history,
            calendar: calendar,
            dayKey: key
        )
        XCTAssertEqual(days.count, 7)
        XCTAssertEqual(days.first?.key, "2026-03-09")
        XCTAssertEqual(days.last?.key, "2026-03-15")
        XCTAssertEqual(days[2].steps, 12_000)
        XCTAssertTrue(days[2].metGoal)
        XCTAssertFalse(days[0].metGoal)
        XCTAssertEqual(CalendarStats.weekTotal(days: days), 13_500)
    }

    func testMonthGridMondayFirstAndPadding() {
        // March 2026 starts on Sunday → grid should start Mon 2026-02-23
        let history = [
            "2026-03-01": record(10_000),
            "2026-03-02": record(2_000),
        ]
        let cells = CalendarStats.monthGrid(
            containing: date("2026-03-15"),
            history: history,
            calendar: calendar,
            dayKey: key
        )
        XCTAssertFalse(cells.isEmpty)
        XCTAssertEqual(cells.count % 7, 0)
        XCTAssertEqual(cells.first?.key, "2026-02-23")
        XCTAssertFalse(cells.first?.isInFocusedMonth ?? true)

        let march1 = cells.first { $0.key == "2026-03-01" }
        XCTAssertNotNil(march1)
        XCTAssertTrue(march1!.isInFocusedMonth)
        XCTAssertTrue(march1!.metGoal)

        let total = CalendarStats.monthTotal(days: cells)
        XCTAssertEqual(total, 12_000) // only in-month days
    }

    func testCompactStepsFormatting() {
        let pl = Locale(identifier: "pl_PL")
        let en = Locale(identifier: "en_US")
        XCTAssertEqual(CalendarStats.compactSteps(999, locale: pl), "999")
        XCTAssertEqual(CalendarStats.compactSteps(1_000, locale: pl), "1k")
        XCTAssertEqual(CalendarStats.compactSteps(8_200, locale: pl), "8,2k")
        XCTAssertEqual(CalendarStats.compactSteps(8_200, locale: en), "8.2k")
        XCTAssertEqual(CalendarStats.compactSteps(12_000, locale: en), "12k")
    }
}
