import WidgetKit
import SwiftUI
import DayglassShared

struct DayglassWidgetEntry: TimelineEntry {
    let date: Date
    let totalMinutes: Int
    let goalMinutes: Int
    let focusScore: Int
    let archetypeLabel: String
    let accentHex: UInt32
    let streakDays: Int
}

struct DayglassWidgetProvider: TimelineProvider {
    func placeholder(in context: Context) -> DayglassWidgetEntry {
        DayglassWidgetEntry(
            date: Date(),
            totalMinutes: 214,
            goalMinutes: 240,
            focusScore: 82,
            archetypeLabel: "Steady Flow",
            accentHex: 0xF5A65B,
            streakDays: 5
        )
    }

    func getSnapshot(in context: Context, completion: @escaping (DayglassWidgetEntry) -> Void) {
        completion(loadEntry())
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<DayglassWidgetEntry>) -> Void) {
        let entry = loadEntry()
        let next = Calendar.current.date(byAdding: .minute, value: 15, to: Date()) ?? Date()
        completion(Timeline(entries: [entry], policy: .after(next)))
    }

    private func loadEntry() -> DayglassWidgetEntry {
        let store = AppGroupStore.shared
        let prefs = store.loadPreferences()
        let milestoneTotal = store.loadTodayMilestoneMinutes()
        let lastReport = store.loadHistory().last

        if let last = lastReport, last.dateISO == DayglassFormatters.todayISO() {
            return DayglassWidgetEntry(
                date: Date(),
                totalMinutes: max(last.totalMinutes, milestoneTotal),
                goalMinutes: prefs.dailyGoalMinutes,
                focusScore: last.focusScore,
                archetypeLabel: last.archetype.displayLabel,
                accentHex: last.archetype.accentHex,
                streakDays: last.streakDaysUnderGoal
            )
        }

        let fallbackTotal = milestoneTotal > 0 ? milestoneTotal : (lastReport?.totalMinutes ?? 0)
        return DayglassWidgetEntry(
            date: Date(),
            totalMinutes: fallbackTotal,
            goalMinutes: prefs.dailyGoalMinutes,
            focusScore: lastReport?.focusScore ?? 0,
            archetypeLabel: milestoneTotal > 0 ? "Tracking Live" : "Ready",
            accentHex: 0xF5A65B,
            streakDays: lastReport?.streakDaysUnderGoal ?? 0
        )
    }
}

struct DayglassWidgetView: View {
    let entry: DayglassWidgetEntry
    @Environment(\.widgetFamily) private var family

    var body: some View {
        let safeGoal = max(1, entry.goalMinutes)
        let fraction = min(1.0, Double(entry.totalMinutes) / Double(safeGoal))
        let accent = entry.totalMinutes > safeGoal ? DayglassColors.rose : Color(hex: entry.accentHex)

        Group {
            if family == .systemSmall {
                VStack(spacing: 8) {
                    ZStack {
                        Circle()
                            .trim(from: 0, to: 0.75)
                            .stroke(Color.white.opacity(0.12), style: StrokeStyle(lineWidth: 9, lineCap: .round))
                            .rotationEffect(.degrees(135))
                        Circle()
                            .trim(from: 0, to: max(0.02, 0.75 * fraction))
                            .stroke(accent, style: StrokeStyle(lineWidth: 9, lineCap: .round))
                            .rotationEffect(.degrees(135))
                        Text("\(Int((fraction * 100).rounded()))%")
                            .font(.caption.weight(.bold))
                            .foregroundColor(DayglassColors.textPrimary)
                    }
                    .frame(width: 68, height: 68)

                    Text(DayglassFormatters.formatMinutes(entry.totalMinutes))
                        .font(.headline.weight(.bold))
                        .foregroundColor(DayglassColors.textPrimary)
                    Text(entry.archetypeLabel)
                        .font(.caption2.weight(.semibold))
                        .foregroundColor(accent)
                }
            } else {
                HStack(spacing: 16) {
                    ZStack {
                        Circle()
                            .trim(from: 0, to: 0.75)
                            .stroke(Color.white.opacity(0.12), style: StrokeStyle(lineWidth: 11, lineCap: .round))
                            .rotationEffect(.degrees(135))
                        Circle()
                            .trim(from: 0, to: max(0.02, 0.75 * fraction))
                            .stroke(accent, style: StrokeStyle(lineWidth: 11, lineCap: .round))
                            .rotationEffect(.degrees(135))
                        Text("\(Int((fraction * 100).rounded()))%")
                            .font(.subheadline.weight(.bold))
                            .foregroundColor(DayglassColors.textPrimary)
                    }
                    .frame(width: 84, height: 84)

                    VStack(alignment: .leading, spacing: 4) {
                        Text("DAYGLASS")
                            .font(.caption2.weight(.bold))
                            .tracking(1.0)
                            .foregroundColor(DayglassColors.textMuted)
                        Text(DayglassFormatters.formatMinutes(entry.totalMinutes))
                            .font(.title2.weight(.bold))
                            .foregroundColor(DayglassColors.textPrimary)
                        Text(entry.archetypeLabel)
                            .font(.caption.weight(.semibold))
                            .foregroundColor(accent)
                        Text("Score \(entry.focusScore) · \(entry.streakDays)d streak")
                            .font(.caption2)
                            .foregroundColor(DayglassColors.textSecondary)
                    }
                    Spacer()
                }
            }
        }
        .padding(14)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(DayglassColors.background)
    }
}

@main
struct DayglassWidgetBundle: WidgetBundle {
    var body: some Widget {
        DayglassSummaryWidget()
    }
}

struct DayglassSummaryWidget: Widget {
    let kind: String = "DayglassSummaryWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: DayglassWidgetProvider()) { entry in
            DayglassWidgetView(entry: entry)
        }
        .configurationDisplayName("Dayglass Summary")
        .description("See today's screen time arc, Focus Score, and streak at a glance.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}
