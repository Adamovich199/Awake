import SwiftUI
import DayglassShared

struct TotalActivityView: View {
    let report: DailyReport

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                // Hero Card rendered securely inside the DeviceActivityReportExtension
                VStack(spacing: 12) {
                    Text("LIVE SCREEN TIME")
                        .font(.caption2.weight(.semibold))
                        .tracking(1.1)
                        .foregroundColor(DayglassColors.textMuted)

                    Text(DayglassFormatters.formatMinutes(report.totalMinutes))
                        .font(.system(size: 46, weight: .bold, design: .rounded))
                        .foregroundColor(report.totalMinutes > report.dailyGoalMinutes ? DayglassColors.rose : DayglassColors.textPrimary)

                    Text(report.headline)
                        .font(.subheadline.weight(.medium))
                        .foregroundColor(Color(hex: report.archetype.accentHex))
                        .multilineTextAlignment(.center)

                    HStack(spacing: 10) {
                        statTile(title: "SCORE", value: "\(report.focusScore)", color: DayglassColors.amber)
                        statTile(title: "PICKUPS", value: "\(report.unlockCount)", color: DayglassColors.coral)
                        statTile(title: "PEAK", value: DayglassFormatters.formatHourLabel(report.peakHour), color: DayglassColors.lavender)
                    }
                }
                .padding(20)
                .frame(maxWidth: .infinity)
                .background(DayglassColors.surface)
                .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 24, style: .continuous)
                        .stroke(DayglassColors.borderSubtle, lineWidth: 1)
                )

                // Top Apps Card
                VStack(alignment: .leading, spacing: 12) {
                    Text("Per-App Breakdown")
                        .font(.headline)
                        .foregroundColor(DayglassColors.textPrimary)

                    if report.topApps.isEmpty {
                        Text("No app usage recorded yet today.")
                            .font(.subheadline)
                            .foregroundColor(DayglassColors.textSecondary)
                    } else {
                        let maxMin = max(1, report.topApps.map(\.durationMinutes).max() ?? 1)
                        ForEach(report.topApps) { app in
                            VStack(spacing: 6) {
                                HStack {
                                    Text(app.appName)
                                        .font(.subheadline.weight(.semibold))
                                        .foregroundColor(DayglassColors.textPrimary)
                                    Spacer()
                                    Text(DayglassFormatters.formatMinutes(app.durationMinutes))
                                        .font(.subheadline.weight(.bold))
                                        .foregroundColor(Color(hex: app.category.hexColor))
                                }
                                GeometryReader { geo in
                                    ZStack(alignment: .leading) {
                                        Capsule().fill(Color.white.opacity(0.08))
                                        Capsule()
                                            .fill(Color(hex: app.category.hexColor))
                                            .frame(width: geo.size.width * CGFloat(app.durationMinutes) / CGFloat(maxMin))
                                    }
                                }
                                .frame(height: 6)
                            }
                            .padding(.vertical, 4)
                        }
                    }
                }
                .padding(20)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(DayglassColors.surface)
                .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))

                // Narrative & Tip
                VStack(alignment: .leading, spacing: 8) {
                    Text(report.archetype.displayLabel.uppercased())
                        .font(.caption2.weight(.bold))
                        .tracking(1.0)
                        .foregroundColor(Color(hex: report.archetype.accentHex))
                    Text(report.narrative)
                        .font(.subheadline)
                        .foregroundColor(DayglassColors.textSecondary)
                    Divider().background(DayglassColors.borderSubtle)
                    Text(report.tip)
                        .font(.footnote)
                        .foregroundColor(DayglassColors.textPrimary)
                }
                .padding(20)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(DayglassColors.surface)
                .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
            }
            .padding(16)
        }
        .background(DayglassColors.background)
    }

    private func statTile(title: String, value: String, color: Color) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title)
                .font(.caption2.weight(.semibold))
                .foregroundColor(DayglassColors.textMuted)
            Text(value)
                .font(.headline.weight(.bold))
                .foregroundColor(color)
        }
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(DayglassColors.surfaceElevated)
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
    }
}
