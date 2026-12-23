import XCTest
@testable import DayglassShared

final class DailyReportEngineTests: XCTestCase {
    func testSteadyFlowUnderGoal() {
        let snap = DayglassSampleData.sampleSnapshot(dateISO: "2026-12-22")
        let report = DailyReportEngine.generate(
            snapshot: snap,
            dailyGoalMinutes: 240,
            previousDayTotalMinutes: 252,
            streakDaysUnderGoal: 5
        )
        XCTAssertEqual(report.platform, "ios")
        XCTAssertEqual(report.deltaFromPreviousMinutes, -38)
        XCTAssertEqual(report.streakDaysUnderGoal, 5)
        XCTAssertGreaterThanOrEqual(report.focusScore, 75)
        XCTAssertEqual(report.archetype, .dawnKeeper)
    }

    func testNightOwlDetection() {
        var hourly = Array(repeating: 0, count: 24)
        hourly[14] = 35
        hourly[22] = 30
        hourly[23] = 45
        hourly[0] = 20
        let snap = DailyUsageSnapshot(
            dateISO: "2026-12-22",
            totalMinutes: 130,
            unlockCount: 40,
            sessionCount: 15,
            longestBreakMinutes: 70,
            firstActiveMinuteOfDay: 840,
            hourlyMinutes: hourly,
            apps: [AppUsageEntry(id: "app.tt", appName: "TikTok", category: .social, durationMinutes: 130, sessionCount: 15)]
        )
        let report = DailyReportEngine.generate(
            snapshot: snap,
            dailyGoalMinutes: 120,
            previousDayTotalMinutes: nil,
            streakDaysUnderGoal: 0
        )
        XCTAssertEqual(report.archetype, .nightOwl)
        XCTAssertLessThan(report.focusScore, 80)
    }
}
