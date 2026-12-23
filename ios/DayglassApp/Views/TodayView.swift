import SwiftUI
import DeviceActivity
import DayglassShared

struct TodayView: View {
    @EnvironmentObject private var manager: ScreenTimeManager

    var body: some View {
        if manager.isAuthorized && !manager.previewModeOnSimulator {
            // Renders Apple's real sandboxed per-app DeviceActivityReport directly on device!
            DeviceActivityReport(.totalActivity, filter: manager.todayFilter())
                .background(DayglassColors.background)
        } else {
            let report = DayglassSampleData.sampleReport(goalMinutes: manager.preferences.dailyGoalMinutes)
            ScrollView {
                VStack(spacing: 16) {
                    HStack {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Dayglass")
                                .font(.title2.weight(.bold))
                                .foregroundColor(DayglassColors.textPrimary)
                            Text("Simulator Preview")
                                .font(.caption)
                                .foregroundColor(DayglassColors.amber)
                        }
                        Spacer()
                        Text("\(report.streakDaysUnderGoal)d streak")
                            .font(.caption.weight(.semibold))
                            .foregroundColor(DayglassColors.sage)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 6)
                            .background(DayglassColors.sage.opacity(0.16))
                            .clipShape(Capsule())
                    }

                    GlassCard {
                        HStack {
                            Spacer()
                            DayglassRingView(
                                totalMinutes: report.totalMinutes,
                                goalMinutes: report.dailyGoalMinutes,
                                categories: report.categories
                            )
                            Spacer()
                        }
                        HStack(spacing: 10) {
                            MetricPillView(label: "Score", value: "\(report.focusScore)", accent: DayglassColors.amber)
                            MetricPillView(label: "Pickups", value: "\(report.unlockCount)", accent: DayglassColors.coral)
                            MetricPillView(label: "Longest Off", value: DayglassFormatters.formatMinutes(report.longestBreakMinutes), accent: DayglassColors.sage)
                        }
                        .padding(.top, 14)
                    }

                    GlassCard {
                        Text("24-Hour Rhythm")
                            .font(.headline)
                            .foregroundColor(DayglassColors.textPrimary)
                            .padding(.bottom, 12)
                        HourlyRhythmView(hourlyMinutes: report.hourlyMinutes)
                    }
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 16)
            }
            .background(DayglassColors.background.ignoresSafeArea())
        }
    }
}
