import SwiftUI
import AwakeShared

struct HistoryView: View {
    @EnvironmentObject private var manager: ScreenTimeManager

    var body: some View {
        let reports = manager.history
        let goal = manager.preferences.dailyGoalMinutes
        let avg = reports.isEmpty ? 0 : reports.map(\.totalMinutes).reduce(0, +) / reports.count
        let avgScore = reports.isEmpty ? 0 : reports.map(\.focusScore).reduce(0, +) / reports.count
        let maxVal = max(goal, reports.map(\.totalMinutes).max() ?? goal)

        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("7-Day Rhythm")
                    .font(.title2.weight(.bold))
                    .foregroundColor(AwakeColors.textPrimary)

                HStack(spacing: 10) {
                    MetricPillView(label: "Avg / Day", value: AwakeFormatters.formatMinutes(avg), accent: AwakeColors.amber)
                    MetricPillView(label: "Avg Score", value: "\(avgScore)", accent: AwakeColors.coral)
                    MetricPillView(label: "Goal", value: AwakeFormatters.formatMinutes(goal), accent: AwakeColors.sage)
                }

                GlassCard {
                    Text("Daily Totals")
                        .font(.headline)
                        .foregroundColor(AwakeColors.textPrimary)
                        .padding(.bottom, 16)

                    HStack(alignment: .bottom, spacing: 10) {
                        ForEach(reports) { r in
                            let ratio = CGFloat(r.totalMinutes) / CGFloat(max(1, maxVal))
                            VStack(spacing: 6) {
                                RoundedRectangle(cornerRadius: 8, style: .continuous)
                                    .fill(r.totalMinutes <= r.dailyGoalMinutes ? AwakeColors.amber : AwakeColors.rose)
                                    .frame(height: max(12, ratio * 130))
                                Text(String(r.dateISO.suffix(2)))
                                    .font(.caption2)
                                    .foregroundColor(AwakeColors.textMuted)
                            }
                            .frame(maxWidth: .infinity)
                        }
                    }
                    .frame(height: 150, alignment: .bottom)
                }

                ForEach(reports.reversed()) { r in
                    HStack {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(r.dateISO)
                                .font(.subheadline.weight(.semibold))
                                .foregroundColor(AwakeColors.textPrimary)
                            Text(r.archetype.displayLabel)
                                .font(.caption)
                                .foregroundColor(Color(hex: r.archetype.accentHex))
                        }
                        Spacer()
                        VStack(alignment: .trailing, spacing: 2) {
                            Text(AwakeFormatters.formatMinutes(r.totalMinutes))
                                .font(.subheadline.weight(.bold))
                                .foregroundColor(AwakeColors.textPrimary)
                            Text("Score \(r.focusScore)")
                                .font(.caption2)
                                .foregroundColor(AwakeColors.textMuted)
                        }
                    }
                    .padding(16)
                    .background(AwakeColors.surface)
                    .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
                }
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
        }
        .background(AwakeColors.background.ignoresSafeArea())
    }
}
