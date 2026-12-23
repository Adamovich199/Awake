import Foundation

public enum DayglassSampleData {
    public static func sampleSnapshot(dateISO: String = DayglassFormatters.todayISO()) -> DailyUsageSnapshot {
        DailyUsageSnapshot(
            dateISO: dateISO,
            totalMinutes: 214,
            unlockCount: 38,
            sessionCount: 31,
            longestBreakMinutes: 142,
            firstActiveMinuteOfDay: 494,
            hourlyMinutes: [0, 0, 0, 0, 0, 0, 0, 0, 12, 18, 14, 9, 22, 16, 11, 8, 14, 19, 15, 16, 20, 14, 6, 0],
            apps: [
                AppUsageEntry(id: "com.burbn.instagram", appName: "Instagram", category: .social, durationMinutes: 42, sessionCount: 9, dailyLimitMinutes: 45),
                AppUsageEntry(id: "com.google.ios.youtube", appName: "YouTube", category: .video, durationMinutes: 38, sessionCount: 4),
                AppUsageEntry(id: "net.whatsapp.WhatsApp", appName: "WhatsApp", category: .messaging, durationMinutes: 31, sessionCount: 11),
                AppUsageEntry(id: "notion.id", appName: "Notion", category: .productivity, durationMinutes: 29, sessionCount: 3),
                AppUsageEntry(id: "com.tinyspeck.chatlyio", appName: "Slack", category: .productivity, durationMinutes: 27, sessionCount: 4)
            ]
        )
    }

    public static func sampleReport(goalMinutes: Int = 240) -> DailyReport {
        DailyReportEngine.generate(
            snapshot: sampleSnapshot(),
            dailyGoalMinutes: goalMinutes,
            previousDayTotalMinutes: 252,
            streakDaysUnderGoal: 5
        )
    }

    public static func sampleWeek(goalMinutes: Int = 240) -> [DailyReport] {
        let totals = [192, 268, 224, 210, 252, 185, 214]
        let fmt = DateFormatter()
        fmt.dateFormat = "yyyy-MM-dd"
        fmt.locale = Locale(identifier: "en_US_POSIX")
        return totals.enumerated().map { idx, total in
            let day = Calendar.current.date(byAdding: .day, value: -(totals.count - 1 - idx), to: Date()) ?? Date()
            let iso = fmt.string(from: day)
            let snap = DailyUsageSnapshot(
                dateISO: iso,
                totalMinutes: total,
                unlockCount: 30 + idx * 3,
                sessionCount: 24 + idx,
                longestBreakMinutes: 110 + idx * 5,
                firstActiveMinuteOfDay: 465 + idx * 4,
                hourlyMinutes: sampleSnapshot().hourlyMinutes,
                apps: sampleSnapshot().apps
            )
            return DailyReportEngine.generate(
                snapshot: snap,
                dailyGoalMinutes: goalMinutes,
                previousDayTotalMinutes: idx == 0 ? nil : totals[idx - 1],
                streakDaysUnderGoal: 5
            )
        }
    }
}
