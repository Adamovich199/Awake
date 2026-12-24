import SwiftUI
import AwakeShared

struct ReportView: View {
    @EnvironmentObject private var manager: ScreenTimeManager

    private var report: DailyReport {
        AwakeSampleData.sampleReport(goalMinutes: manager.preferences.dailyGoalMinutes)
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Daily Report")
                    .font(.title2.weight(.bold))
                    .foregroundColor(AwakeColors.textPrimary)

                // Signature Report Card
                VStack(alignment: .leading, spacing: 16) {
                    HStack(alignment: .top) {
                        VStack(alignment: .leading, spacing: 4) {
                            Text("RHYTHM ARCHETYPE")
                                .font(.caption2.weight(.semibold))
                                .tracking(1.0)
                                .foregroundColor(Color(hex: report.archetype.accentHex))
                            Text(report.archetype.displayLabel)
                                .font(.title.weight(.bold))
                                .foregroundColor(AwakeColors.textPrimary)
                            Text(report.archetype.subtitle)
                                .font(.caption)
                                .foregroundColor(AwakeColors.textSecondary)
                        }
                        Spacer()
                        VStack(spacing: 2) {
                            Text("\(report.focusScore)")
                                .font(.title2.weight(.bold))
                                .foregroundColor(Color(hex: report.archetype.accentHex))
                            Text("SCORE")
                                .font(.system(size: 9, weight: .semibold))
                                .foregroundColor(AwakeColors.textMuted)
                        }
                        .frame(width: 68, height: 68)
                        .background(AwakeColors.background.opacity(0.75))
                        .clipShape(Circle())
                    }

                    Text(report.headline)
                        .font(.headline)
                        .foregroundColor(AwakeColors.textPrimary)

                    Text(report.narrative)
                        .font(.subheadline)
                        .foregroundColor(AwakeColors.textSecondary)

                    HStack(spacing: 10) {
                        MetricPillView(label: "Total", value: AwakeFormatters.formatMinutes(report.totalMinutes), accent: AwakeColors.textPrimary)
                        MetricPillView(label: "Peak", value: AwakeFormatters.formatHourLabel(report.peakHour), accent: AwakeColors.coral)
                    }
                }
                .padding(22)
                .background(
                    LinearGradient(
                        colors: [Color(hex: report.archetype.accentHex).opacity(0.24), AwakeColors.surface],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )
                .clipShape(RoundedRectangle(cornerRadius: 28, style: .continuous))

                GlassCard {
                    Text("TONIGHT'S NUDGE")
                        .font(.caption2.weight(.semibold))
                        .foregroundColor(AwakeColors.amber)
                        .padding(.bottom, 6)
                    Text(report.tip)
                        .font(.subheadline)
                        .foregroundColor(AwakeColors.textPrimary)
                }

                if !manager.milestones.isEmpty {
                    GlassCard {
                        Text("TODAY'S BACKGROUND MILESTONES")
                            .font(.caption2.weight(.semibold))
                            .foregroundColor(AwakeColors.sage)
                            .padding(.bottom, 8)
                        ForEach(manager.milestones.prefix(5)) { m in
                            HStack {
                                Text(m.label)
                                    .font(.subheadline)
                                    .foregroundColor(AwakeColors.textPrimary)
                                Spacer()
                                Text(AwakeFormatters.formatMinutes(m.thresholdMinutes))
                                    .font(.caption.weight(.semibold))
                                    .foregroundColor(AwakeColors.amber)
                            }
                            .padding(.vertical, 4)
                        }
                    }
                }

                ShareLink(item: DailyReportEngine.toShareText(report)) {
                    Label("Share Report Card", systemImage: "square.and.arrow.up")
                        .font(.headline)
                        .foregroundColor(AwakeColors.background)
                        .frame(maxWidth: .infinity)
                        .frame(height: 52)
                        .background(AwakeColors.amber)
                        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                }
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
        }
        .background(AwakeColors.background.ignoresSafeArea())
    }
}
