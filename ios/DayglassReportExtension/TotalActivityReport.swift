import DeviceActivity
import SwiftUI
import DayglassShared

/// Runs inside Apple's privacy-preserving DeviceActivityReportExtension sandbox.
/// Reads real per-app durations, categories, pickups, and hourly rhythm directly on-device.
struct TotalActivityReport: DeviceActivityReportScene {
    let context: DeviceActivityReport.Context = .totalActivity
    let content: (DailyReport) -> TotalActivityView

    func makeConfiguration(representing data: DeviceActivityResults<DeviceActivityData>) async -> DailyReport {
        var totalSeconds: TimeInterval = 0
        var totalPickups = 0
        var appMinutesById: [String: (name: String, category: AppCategory, minutes: Int, pickups: Int)] = [:]
        var hourlySeconds = Array(repeating: TimeInterval(0), count: 24)
        var firstActiveMinute: Int? = nil

        let calendar = Calendar.current

        for await deviceData in data {
            for await segment in deviceData.activitySegments {
                totalSeconds += segment.totalActivityDuration

                let hour = calendar.component(.hour, from: segment.dateInterval.start)
                if hour >= 0 && hour < 24 {
                    hourlySeconds[hour] += segment.totalActivityDuration
                }

                if segment.totalActivityDuration > 60 {
                    let minuteOfDay = hour * 60 + calendar.component(.minute, from: segment.dateInterval.start)
                    if let current = firstActiveMinute {
                        firstActiveMinute = min(current, minuteOfDay)
                    } else {
                        firstActiveMinute = minuteOfDay
                    }
                }

                for await categoryActivity in segment.categories {
                    let resolvedCat = AppCategory.fromAppleCategoryName(categoryActivity.category.localizedDisplayName)
                    for await appActivity in categoryActivity.applications {
                        let duration = appActivity.totalActivityDuration
                        guard duration >= 30 else { continue }
                        let displayName = appActivity.application.localizedDisplayName ?? "App"
                        let bundleId = appActivity.application.bundleIdentifier ?? displayName
                        let mins = Int((duration / 60.0).rounded())
                        let pickups = appActivity.numberOfPickups
                        totalPickups += pickups

                        let prev = appMinutesById[bundleId]
                        appMinutesById[bundleId] = (
                            name: displayName,
                            category: resolvedCat,
                            minutes: (prev?.minutes ?? 0) + mins,
                            pickups: (prev?.pickups ?? 0) + pickups
                        )
                    }
                }
            }
        }

        let sortedApps = appMinutesById.map { id, info in
            AppUsageEntry(
                id: id,
                appName: info.name,
                category: info.category,
                durationMinutes: info.minutes,
                sessionCount: max(1, info.pickups)
            )
        }.sorted { $0.durationMinutes > $1.durationMinutes }

        let hourlyMinutes = hourlySeconds.map { Int(($0 / 60.0).rounded()) }
        let totalMinutes = Int((totalSeconds / 60.0).rounded())
        let prefs = AppGroupStore.shared.loadPreferences()
        let prevHistory = AppGroupStore.shared.loadHistory()
        let yesterdayTotal = prevHistory.last(where: { $0.dateISO != DayglassFormatters.todayISO() })?.totalMinutes

        let snapshot = DailyUsageSnapshot(
            dateISO: DayglassFormatters.todayISO(),
            totalMinutes: totalMinutes,
            unlockCount: totalPickups,
            sessionCount: max(totalPickups, sortedApps.count),
            longestBreakMinutes: estimateLongestQuietStretch(hourlyMinutes: hourlyMinutes),
            firstActiveMinuteOfDay: firstActiveMinute,
            hourlyMinutes: hourlyMinutes,
            apps: sortedApps
        )

        return DailyReportEngine.generate(
            snapshot: snapshot,
            dailyGoalMinutes: prefs.dailyGoalMinutes,
            previousDayTotalMinutes: yesterdayTotal,
            streakDaysUnderGoal: max(totalMinutes <= prefs.dailyGoalMinutes ? 1 : 0, prevHistory.last?.streakDaysUnderGoal ?? 0)
        )
    }

    private func estimateLongestQuietStretch(hourlyMinutes: [Int]) -> Int {
        var longestHours = 0
        var current = 0
        for h in 6...23 {
            if hourlyMinutes[h] == 0 {
                current += 1
                longestHours = max(longestHours, current)
            } else {
                current = 0
            }
        }
        return longestHours * 60
    }
}
