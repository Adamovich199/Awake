import SwiftUI
import AwakeShared

struct TodayView: View {
    @EnvironmentObject private var store: AwakeDemoStore

    var body: some View {
        let report = store.currentReport

        ScrollView {
            VStack(spacing: 16) {
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Awake")
                            .font(.title2.weight(.bold))
                            .foregroundColor(AwakeColors.textPrimary)
                        Text("Free-ID Test Build · Interactive")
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

                // Hero Awake Ring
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
                        MetricPillView(label: "Score", value: "\(report.focusScore)", accent: Color(hex: report.archetype.accentHex))
                        MetricPillView(label: "Pickups", value: "\(report.unlockCount)", accent: AwakeColors.coral)
                        MetricPillView(label: "Off", value: AwakeFormatters.formatMinutes(report.longestBreakMinutes), accent: AwakeColors.sage)
                    }
                    .padding(.top, 14)
                }

                // Live Deep Focus Timer
                GlassCard {
                    if let endsAt = store.activeFocusEndsAt, endsAt > Date() {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("FOCUS STRETCH ACTIVE")
                                .font(.caption2.weight(.semibold))
                                .tracking(1.0)
                                .foregroundColor(AwakeColors.sage)
                            HStack {
                                Text(endsAt, style: .timer)
                                    .font(.system(size: 30, weight: .bold, design: .rounded))
                                    .foregroundColor(AwakeColors.textPrimary)
                                Spacer()
                                Button("End") {
                                    store.stopFocusTimer()
                                }
                                .font(.subheadline.weight(.bold))
                                .foregroundColor(AwakeColors.rose)
                            }
                            Text("You'll get a gentle local notification when your quiet stretch finishes.")
                                .font(.caption)
                                .foregroundColor(AwakeColors.textSecondary)
                        }
                    } else {
                        VStack(alignment: .leading, spacing: 10) {
                            Text("DEEP FOCUS PAUSE")
                                .font(.caption2.weight(.semibold))
                                .tracking(1.0)
                                .foregroundColor(AwakeColors.lavender)
                            Text("Start a screen-free stretch with a completion alert")
                                .font(.subheadline.weight(.semibold))
                                .foregroundColor(AwakeColors.textPrimary)
                            HStack(spacing: 8) {
                                ForEach([25, 45, 60], id: \.self) { mins in
                                    Button {
                                        store.startFocusTimer(minutes: mins)
                                    } label: {
                                        Text("\(mins)m")
                                            .font(.subheadline.weight(.bold))
                                            .foregroundColor(AwakeColors.amber)
                                            .frame(maxWidth: .infinity)
                                            .frame(height: 40)
                                            .background(AwakeColors.surfaceElevated)
                                            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                                    }
                                }
                            }
                        }
                    }
                }

                // Try Different Day Archetypes + Quick Log
                GlassCard {
                    Text("Try a Day Preset")
                        .font(.headline)
                        .foregroundColor(AwakeColors.textPrimary)
                        .padding(.bottom, 10)
                    HStack(spacing: 8) {
                        presetChip("Calm", key: "calm")
                        presetChip("Night", key: "night")
                        presetChip("Busy", key: "busy")
                        presetChip("Reset", key: "default")
                    }
                    Divider().background(AwakeColors.borderSubtle).padding(.vertical, 12)
                    Text("Quick Log Test")
                        .font(.caption.weight(.semibold))
                        .foregroundColor(AwakeColors.textMuted)
                        .padding(.bottom, 8)
                    HStack(spacing: 8) {
                        logButton("+15m IG", app: "Instagram", cat: .social, mins: 15, color: AwakeColors.coral)
                        logButton("+20m YT", app: "YouTube", cat: .video, mins: 20, color: AwakeColors.amber)
                        logButton("+25m Work", app: "Notion", cat: .productivity, mins: 25, color: AwakeColors.sage)
                    }
                }

                // 24-Hour Rhythm
                GlassCard {
                    HStack {
                        Text("24-Hour Rhythm")
                            .font(.headline)
                            .foregroundColor(AwakeColors.textPrimary)
                        Spacer()
                        Text("Peak \(AwakeFormatters.formatHourLabel(report.peakHour))")
                            .font(.caption.weight(.semibold))
                            .foregroundColor(AwakeColors.amber)
                    }
                    .padding(.bottom, 12)
                    HourlyRhythmView(hourlyMinutes: report.hourlyMinutes)
                }
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
        }
        .background(AwakeColors.background.ignoresSafeArea())
    }

    private func presetChip(_ title: String, key: String) -> some View {
        Button {
            store.loadPreset(key)
        } label: {
            Text(title)
                .font(.caption.weight(.semibold))
                .foregroundColor(AwakeColors.textPrimary)
                .frame(maxWidth: .infinity)
                .frame(height: 34)
                .background(AwakeColors.surfaceElevated)
                .clipShape(Capsule())
        }
    }

    private func logButton(_ title: String, app: String, cat: AppCategory, mins: Int, color: Color) -> some View {
        Button {
            store.logQuickMinutes(appName: app, category: cat, addedMinutes: mins)
        } label: {
            Text(title)
                .font(.caption.weight(.bold))
                .foregroundColor(color)
                .frame(maxWidth: .infinity)
                .frame(height: 36)
                .background(color.opacity(0.14))
                .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
        }
    }
}
