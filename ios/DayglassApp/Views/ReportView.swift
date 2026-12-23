import SwiftUI
import DayglassShared

struct ReportView: View {
    @EnvironmentObject private var manager: ScreenTimeManager

    private var report: DailyReport {
        DayglassSampleData.sampleReport(goalMinutes: manager.preferences.dailyGoalMinutes)
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Daily Report")
                    .font(.title2.weight(.bold))
                    .foregroundColor(DayglassColors.textPrimary)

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
                                .foregroundColor(DayglassColors.textPrimary)
                            Text(report.archetype.subtitle)
                                .font(.caption)
                                .foregroundColor(DayglassColors.textSecondary)
                        }
                        Spacer()
                        VStack(spacing: 2) {
                            Text("\(report.focusScore)")
                                .font(.title2.weight(.bold))
                                .foregroundColor(Color(hex: report.archetype.accentHex))
                            Text("SCORE")
                                .font(.system(size: 9, weight: .semibold))
                                .foregroundColor(DayglassColors.textMuted)
                        }
                        .frame(width: 68, height: 68)
                        .background(DayglassColors.background.opacity(0.75))
                        .clipShape(Circle())
                    }

                    Text(report.headline)
                        .font(.headline)
                        .foregroundColor(DayglassColors.textPrimary)

                    Text(report.narrative)
                        .font(.subheadline)
                        .foregroundColor(DayglassColors.textSecondary)

                    HStack(spacing: 10) {
                        MetricPillView(label: "Total", value: DayglassFormatters.formatMinutes(report.totalMinutes), accent: DayglassColors.textPrimary)
                        MetricPillView(label: "Peak", value: DayglassFormatters.formatHourLabel(report.peakHour), accent: DayglassColors.coral)
                    }
                }
                .padding(22)
                .background(
                    LinearGradient(
                        colors: [Color(hex: report.archetype.accentHex).opacity(0.24), DayglassColors.surface],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )
                .clipShape(RoundedRectangle(cornerRadius: 28, style: .continuous))

                GlassCard {
                    Text("TONIGHT'S NUDGE")
                        .font(.caption2.weight(.semibold))
                        .foregroundColor(DayglassColors.amber)
                        .padding(.bottom, 6)
                    Text(report.tip)
                        .font(.subheadline)
                        .foregroundColor(DayglassColors.textPrimary)
                }

                if !manager.milestones.isEmpty {
                    GlassCard {
                        Text("TODAY'S BACKGROUND MILESTONES")
                            .font(.caption2.weight(.semibold))
                            .foregroundColor(DayglassColors.sage)
                            .padding(.bottom, 8)
                        ForEach(manager.milestones.prefix(5)) { m in
                            HStack {
                                Text(m.label)
                                    .font(.subheadline)
                                    .foregroundColor(DayglassColors.textPrimary)
                                Spacer()
                                Text(DayglassFormatters.formatMinutes(m.thresholdMinutes))
                                    .font(.caption.weight(.semibold))
                                    .foregroundColor(DayglassColors.amber)
                            }
                            .padding(.vertical, 4)
                        }
                    }
                }

                ShareLink(item: DailyReportEngine.toShareText(report)) {
                    Label("Share Report Card", systemImage: "square.and.arrow.up")
                        .font(.headline)
                        .foregroundColor(DayglassColors.background)
                        .frame(maxWidth: .infinity)
                        .frame(height: 52)
                        .background(DayglassColors.amber)
                        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                }
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
        }
        .background(DayglassColors.background.ignoresSafeArea())
    }
}
