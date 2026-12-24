import SwiftUI
import AwakeShared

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
                        .foregroundColor(AwakeColors.textMuted)

                    Text(AwakeFormatters.formatMinutes(report.totalMinutes))
                        .font(.system(size: 46, weight: .bold, design: .rounded))
                        .foregroundColor(report.totalMinutes > report.dailyGoalMinutes ? AwakeColors.rose : AwakeColors.textPrimary)

                    Text(report.headline)
                        .font(.subheadline.weight(.medium))
                        .foregroundColor(Color(hex: report.archetype.accentHex))
                        .multilineTextAlignment(.center)

                    HStack(spacing: 10) {
                        statTile(title: "SCORE", value: "\(report.focusScore)", color: AwakeColors.amber)
                        statTile(title: "PICKUPS", value: "\(report.unlockCount)", color: AwakeColors.coral)
                        statTile(title: "PEAK", value: AwakeFormatters.formatHourLabel(report.peakHour), color: AwakeColors.lavender)
                    }
                }
                .padding(20)
                .frame(maxWidth: .infinity)
                .background(AwakeColors.surface)
                .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 24, style: .continuous)
                        .stroke(AwakeColors.borderSubtle, lineWidth: 1)
                )

                // Top Apps Card
                VStack(alignment: .leading, spacing: 12) {
                    Text("Per-App Breakdown")
                        .font(.headline)
                        .foregroundColor(AwakeColors.textPrimary)

                    if report.topApps.isEmpty {
                        Text("No app usage recorded yet today.")
                            .font(.subheadline)
                            .foregroundColor(AwakeColors.textSecondary)
                    } else {
                        let maxMin = max(1, report.topApps.map(\.durationMinutes).max() ?? 1)
                        ForEach(report.topApps) { app in
                            VStack(spacing: 6) {
                                HStack {
                                    Text(app.appName)
                                        .font(.subheadline.weight(.semibold))
                                        .foregroundColor(AwakeColors.textPrimary)
                                    Spacer()
                                    Text(AwakeFormatters.formatMinutes(app.durationMinutes))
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
                .background(AwakeColors.surface)
                .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))

                // Narrative & Tip
                VStack(alignment: .leading, spacing: 8) {
                    Text(report.archetype.displayLabel.uppercased())
                        .font(.caption2.weight(.bold))
                        .tracking(1.0)
                        .foregroundColor(Color(hex: report.archetype.accentHex))
                    Text(report.narrative)
                        .font(.subheadline)
                        .foregroundColor(AwakeColors.textSecondary)
                    Divider().background(AwakeColors.borderSubtle)
                    Text(report.tip)
                        .font(.footnote)
                        .foregroundColor(AwakeColors.textPrimary)
                }
                .padding(20)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(AwakeColors.surface)
                .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
            }
            .padding(16)
        }
        .background(AwakeColors.background)
    }

    private func statTile(title: String, value: String, color: Color) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title)
                .font(.caption2.weight(.semibold))
                .foregroundColor(AwakeColors.textMuted)
            Text(value)
                .font(.headline.weight(.bold))
                .foregroundColor(color)
        }
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(AwakeColors.surfaceElevated)
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
    }
}
