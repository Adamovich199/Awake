import SwiftUI
import DeviceActivity
import AwakeShared

struct TodayView: View {
    @EnvironmentObject private var manager: ScreenTimeManager

    var body: some View {
        if manager.isAuthorized && !manager.previewModeOnSimulator {
            // Renders Apple's real sandboxed per-app DeviceActivityReport directly on device!
            DeviceActivityReport(.totalActivity, filter: manager.todayFilter())
                .background(AwakeColors.background)
        } else {
            let report = AwakeSampleData.sampleReport(goalMinutes: manager.preferences.dailyGoalMinutes)
            ScrollView {
                VStack(spacing: 16) {
                    HStack {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Awake")
                                .font(.title2.weight(.bold))
                                .foregroundColor(AwakeColors.textPrimary)
                            Text("Simulator Preview")
                                .font(.caption)
                                .foregroundColor(AwakeColors.amber)
                        }
                        Spacer()
                        Text("\(report.streakDaysUnderGoal)d streak")
                            .font(.caption.weight(.semibold))
                            .foregroundColor(AwakeColors.sage)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 6)
                            .background(AwakeColors.sage.opacity(0.16))
                            .clipShape(Capsule())
                    }

                    GlassCard {
                        HStack {
                            Spacer()
                            AwakeRingView(
                                totalMinutes: report.totalMinutes,
                                goalMinutes: report.dailyGoalMinutes,
                                categories: report.categories
                            )
                            Spacer()
                        }
                        HStack(spacing: 10) {
                            MetricPillView(label: "Score", value: "\(report.focusScore)", accent: AwakeColors.amber)
                            MetricPillView(label: "Pickups", value: "\(report.unlockCount)", accent: AwakeColors.coral)
                            MetricPillView(label: "Longest Off", value: AwakeFormatters.formatMinutes(report.longestBreakMinutes), accent: AwakeColors.sage)
                        }
                        .padding(.top, 14)
                    }

                    GlassCard {
                        Text("24-Hour Rhythm")
                            .font(.headline)
                            .foregroundColor(AwakeColors.textPrimary)
                            .padding(.bottom, 12)
                        HourlyRhythmView(hourlyMinutes: report.hourlyMinutes)
                    }
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 16)
            }
            .background(AwakeColors.background.ignoresSafeArea())
        }
    }
}
