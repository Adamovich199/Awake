import Foundation

/// Exact Swift implementation of the Dayglass Daily Report Specification v1.0,
/// mirroring Android's DailyReportGenerator.kt.
public enum DailyReportEngine {

    private static let nightHoursPenalty: Set<Int> = [23, 0, 1, 2, 3, 4]
    private static let nightHoursArchetype: Set<Int> = [22, 23, 0, 1, 2, 3, 4]

    public static func generate(
        snapshot: DailyUsageSnapshot,
        dailyGoalMinutes: Int,
        previousDayTotalMinutes: Int?,
        streakDaysUnderGoal: Int
    ) -> DailyReport {
        let safeGoal = max(30, dailyGoalMinutes)
        let totalMin = snapshot.totalMinutes

        // 1. Category breakdown
        var categoryTotals: [AppCategory: Int] = [:]
        for app in snapshot.apps {
            categoryTotals[app.category, default: 0] += app.durationMinutes
        }
        let appTotalMin = max(1, categoryTotals.values.reduce(0, +))
        let categories = categoryTotals
            .sorted { $0.value > $1.value }
            .map { key, mins in
                let pct = Int(((Double(mins) / Double(appTotalMin)) * 100.0).rounded())
                return CategoryBreakdown(category: key, durationMinutes: mins, percentage: pct)
            }

        // 2. Focus Score (0..100)
        var score = 100.0
        let ratio = Double(totalMin) / Double(safeGoal)
        if ratio <= 0.80 {
            score += 5.0
        } else if ratio > 1.0 {
            score -= min(35.0, (ratio - 1.0) * 45.0)
        }

        let weightedDrainMinutes = categories.reduce(0.0) { acc, item in
            acc + Double(item.durationMinutes) * item.category.drainWeight
        }
        let weightedDrainShare = weightedDrainMinutes / Double(max(1, totalMin))
        score -= min(15.0, weightedDrainShare * 18.0)

        if snapshot.unlockCount > 35 {
            score -= min(15.0, Double(snapshot.unlockCount - 35) * 0.25)
        }

        let nightMinutesPenalty = nightHoursPenalty.reduce(0) { acc, h in
            acc + (h < snapshot.hourlyMinutes.count ? snapshot.hourlyMinutes[h] : 0)
        }
        let nightSharePenalty = Double(nightMinutesPenalty) / Double(max(1, totalMin))
        score -= min(10.0, nightSharePenalty * 28.0)

        let focusScore = min(100, max(0, Int(score.rounded())))

        // 3. Rhythm Archetype
        let nightMinutesArchetype = nightHoursArchetype.reduce(0) { acc, h in
            acc + (h < snapshot.hourlyMinutes.count ? snapshot.hourlyMinutes[h] : 0)
        }
        let nightShareArchetype = Double(nightMinutesArchetype) / Double(max(1, totalMin))
        let avgSessionMinutes = Double(totalMin) / Double(max(1, snapshot.sessionCount))

        let archetype: RhythmArchetype
        if nightShareArchetype >= 0.20 && totalMin >= 20 {
            archetype = .nightOwl
        } else if totalMin >= 60 && avgSessionMinutes >= 10.0 && snapshot.unlockCount <= 40 {
            archetype = .deepDiver
        } else if snapshot.unlockCount >= 75 {
            archetype = .busySpark
        } else if Double(totalMin) > Double(safeGoal) * 1.25 {
            archetype = .driftDay
        } else if (snapshot.firstActiveMinuteOfDay ?? 0) >= 450 && focusScore >= 70 {
            archetype = .dawnKeeper
        } else if focusScore >= 75 {
            archetype = .steadyFlow
        } else {
            archetype = .gentlePause
        }

        // 4. Peak Hour
        let peakHour = snapshot.hourlyMinutes
            .enumerated()
            .max(by: { $0.element < $1.element })?.offset ?? 20

        // 5. Delta & Narrative
        let delta = previousDayTotalMinutes.map { totalMin - $0 }
        let headline = buildHeadline(archetype: archetype, totalMin: totalMin, goalMin: safeGoal)
        let narrative = buildNarrative(snapshot: snapshot, delta: delta)
        let tip = buildTip(archetype: archetype, snapshot: snapshot, peakHour: peakHour)

        return DailyReport(
            dateISO: snapshot.dateISO,
            platform: "ios",
            totalMinutes: totalMin,
            dailyGoalMinutes: safeGoal,
            focusScore: focusScore,
            archetype: archetype,
            unlockCount: snapshot.unlockCount,
            sessionCount: snapshot.sessionCount,
            longestBreakMinutes: snapshot.longestBreakMinutes,
            firstActiveMinuteOfDay: snapshot.firstActiveMinuteOfDay,
            peakHour: peakHour,
            deltaFromPreviousMinutes: delta,
            streakDaysUnderGoal: streakDaysUnderGoal,
            hourlyMinutes: snapshot.hourlyMinutes,
            categories: categories,
            topApps: Array(snapshot.apps.prefix(5)),
            headline: headline,
            narrative: narrative,
            tip: tip
        )
    }

    public static func toShareText(_ report: DailyReport) -> String {
        var lines: [String] = [
            "Dayglass · \(report.dateISO)",
            "Score: \(report.focusScore)/100 · \(report.archetype.displayLabel)",
            "Screen Time: \(DayglassFormatters.formatMinutes(report.totalMinutes)) / \(DayglassFormatters.formatMinutes(report.dailyGoalMinutes)) goal",
            "Pickups: \(report.unlockCount) · Longest Break: \(DayglassFormatters.formatMinutes(report.longestBreakMinutes))"
        ]
        if !report.topApps.isEmpty {
            lines.append("")
            lines.append("Top Apps:")
            for (idx, app) in report.topApps.prefix(3).enumerated() {
                lines.append("\(idx + 1). \(app.appName) — \(DayglassFormatters.formatMinutes(app.durationMinutes))")
            }
        }
        lines.append("")
        lines.append(report.narrative)
        lines.append("")
        lines.append("Tip: \(report.tip)")
        return lines.joined(separator: "\n")
    }

    private static func buildHeadline(archetype: RhythmArchetype, totalMin: Int, goalMin: Int) -> String {
        let diff = goalMin - totalMin
        if diff > 0 {
            return "\(archetype.displayLabel) — \(DayglassFormatters.formatMinutes(diff)) beneath your goal."
        } else if diff == 0 {
            return "\(archetype.displayLabel) — right on your daily goal."
        } else {
            return "\(archetype.displayLabel) — \(DayglassFormatters.formatMinutes(-diff)) over your goal."
        }
    }

    private static func buildNarrative(snapshot: DailyUsageSnapshot, delta: Int?) -> String {
        var parts: [String] = []
        if let delta = delta {
            if delta < -5 {
                parts.append("You spent \(DayglassFormatters.formatMinutes(-delta)) less on glass than yesterday")
            } else if delta > 5 {
                parts.append("You spent \(DayglassFormatters.formatMinutes(delta)) more on glass than yesterday")
            } else {
                parts.append("Your rhythm almost mirrored yesterday")
            }
        } else {
            parts.append("You gathered \(DayglassFormatters.formatMinutes(snapshot.totalMinutes)) across \(snapshot.apps.count) apps today")
        }

        if let first = snapshot.firstActiveMinuteOfDay {
            if delta != nil {
                parts.append("and left your phone resting until \(DayglassFormatters.formatMinuteOfDay(first)).")
            } else {
                parts.append("starting at \(DayglassFormatters.formatMinuteOfDay(first)).")
            }
        }

        let firstSentence = parts.joined(separator: " ")
        if snapshot.longestBreakMinutes >= 30 {
            return "\(firstSentence) Your longest quiet stretch was \(DayglassFormatters.formatMinutes(snapshot.longestBreakMinutes))."
        }
        return firstSentence
    }

    private static func buildTip(archetype: RhythmArchetype, snapshot: DailyUsageSnapshot, peakHour: Int) -> String {
        let topApp = snapshot.apps.first?.appName
        let peakLabel = DayglassFormatters.formatHourLabel(peakHour)
        switch archetype {
        case .nightOwl:
            return "Your screen glow lingered late tonight. Docking your phone outside arm's reach 30 minutes before bed protects tomorrow's energy."
        case .busySpark:
            return "You unlocked \(snapshot.unlockCount) times today. Batching quick checks into hourly windows will make your mind feel noticeably quieter."
        case .driftDay:
            if let topApp = topApp {
                return "\(topApp) led the drift around \(peakLabel). A gentle 45-minute app budget tomorrow could bring you straight back under goal."
            }
            return "Your busiest wave hit around \(peakLabel). Setting a 15-minute wind-down reminder can reclaim an hour tomorrow."
        case .deepDiver:
            return "Beautiful focus stretches today. Try pairing a brief eyes-off break between long sessions to stay refreshed."
        case .dawnKeeper:
            return "Starting calmly after sunrise set the tone for your whole day. Keep guarding that first quiet hour."
        default:
            if let topApp = topApp {
                return "Your brightest peak hit around \(peakLabel) with \(topApp). Keep a calm charging spot ready to lock in tomorrow's streak."
            }
            return "Your brightest peak hit around \(peakLabel). Keep honoring your quiet stretches tomorrow."
        }
    }
}
