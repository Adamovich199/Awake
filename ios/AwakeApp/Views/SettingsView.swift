import SwiftUI
import FamilyControls
import AwakeShared

struct SettingsView: View {
    @EnvironmentObject private var manager: ScreenTimeManager
    @EnvironmentObject private var shieldManager: FocusShieldManager
    @State private var goalMinutes: Double = 240
    @State private var reportHour: Double = 21
    @State private var reportsEnabled: Bool = true
    @State private var showingPicker: Bool = false

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Settings")
                    .font(.title2.weight(.bold))
                    .foregroundColor(AwakeColors.textPrimary)

                GlassCard {
                    HStack {
                        Text("Daily Goal")
                            .font(.headline)
                            .foregroundColor(AwakeColors.textPrimary)
                        Spacer()
                        Text(AwakeFormatters.formatMinutes(Int(goalMinutes)))
                            .font(.headline.weight(.bold))
                            .foregroundColor(AwakeColors.amber)
                    }
                    Slider(value: $goalMinutes, in: 60...600, step: 15) { _ in
                        save()
                    }
                    .tint(AwakeColors.amber)
                    Text("Updates your Screen Time monitoring milestones (50%, 80%, 100%, 125%).")
                        .font(.caption)
                        .foregroundColor(AwakeColors.textSecondary)
                }

                // Focus Shield (ManagedSettingsStore + FamilyActivityPicker)
                GlassCard {
                    HStack {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Focus Shield")
                                .font(.headline)
                                .foregroundColor(AwakeColors.textPrimary)
                            Text(shieldManager.selectedCountLabel)
                                .font(.caption)
                                .foregroundColor(shieldManager.isShieldActive ? AwakeColors.sage : AwakeColors.textSecondary)
                        }
                        Spacer()
                        Button("Choose Apps") {
                            showingPicker = true
                        }
                        .font(.caption.weight(.semibold))
                        .foregroundColor(AwakeColors.amber)
                    }

                    if shieldManager.isShieldActive {
                        Button {
                            shieldManager.clearShield()
                        } label: {
                            Text("End Focus Shield")
                                .font(.subheadline.weight(.semibold))
                                .foregroundColor(AwakeColors.rose)
                                .frame(maxWidth: .infinity)
                                .frame(height: 42)
                                .background(AwakeColors.surfaceElevated)
                                .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                        }
                        .padding(.top, 10)
                    } else {
                        HStack(spacing: 8) {
                            ForEach([25, 45, 60], id: \.self) { mins in
                                Button {
                                    shieldManager.startFocusPause(minutes: mins)
                                } label: {
                                    Text("\(mins)m Pause")
                                        .font(.caption.weight(.semibold))
                                        .foregroundColor(AwakeColors.amber)
                                        .frame(maxWidth: .infinity)
                                        .frame(height: 38)
                                        .background(AwakeColors.surfaceElevated)
                                        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                                }
                            }
                        }
                        .padding(.top, 10)
                    }
                }

                GlassCard {
                    Toggle(isOn: $reportsEnabled) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Nightly Report Digest")
                                .font(.headline)
                                .foregroundColor(AwakeColors.textPrimary)
                            Text("Scheduled local reminder at your preferred time.")
                                .font(.caption)
                                .foregroundColor(AwakeColors.textSecondary)
                        }
                    }
                    .tint(AwakeColors.amber)
                    .onChange(of: reportsEnabled) { _ in save() }

                    Divider().background(AwakeColors.borderSubtle).padding(.vertical, 10)

                    HStack {
                        Text("Delivery time")
                            .font(.subheadline)
                            .foregroundColor(AwakeColors.textSecondary)
                        Spacer()
                        Text(AwakeFormatters.formatHourLabel(Int(reportHour)))
                            .font(.subheadline.weight(.semibold))
                            .foregroundColor(AwakeColors.amber)
                    }
                    Slider(value: $reportHour, in: 17...23, step: 1) { _ in
                        save()
                    }
                    .tint(AwakeColors.amber)

                    Button {
                        NotificationScheduler.sendTestDigest(
                            report: AwakeSampleData.sampleReport(goalMinutes: Int(goalMinutes))
                        )
                    } label: {
                        Text("Send preview notification now")
                            .font(.subheadline.weight(.semibold))
                            .foregroundColor(AwakeColors.amber)
                            .frame(maxWidth: .infinity)
                            .frame(height: 44)
                            .background(AwakeColors.surfaceElevated)
                            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                    }
                    .padding(.top, 10)
                }

                GlassCard {
                    Text("Home Screen Widget")
                        .font(.headline)
                        .foregroundColor(AwakeColors.textPrimary)
                        .padding(.bottom, 4)
                    Text("Long-press your iPhone Home Screen → tap + → search Awake Summary for small and medium live arc widgets.")
                        .font(.caption)
                        .foregroundColor(AwakeColors.textSecondary)
                }

                GlassCard {
                    Text("Screen Time Privacy")
                        .font(.headline)
                        .foregroundColor(AwakeColors.textPrimary)
                        .padding(.bottom, 6)
                    Text("Awake uses Apple's official FamilyControls & DeviceActivity frameworks. Individual app names remain strictly inside Apple's sandboxed report extension.")
                        .font(.caption)
                        .foregroundColor(AwakeColors.textSecondary)
                }
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
        }
        .background(AwakeColors.background.ignoresSafeArea())
        .familyActivityPicker(isPresented: $showingPicker, selection: $shieldManager.selection)
        .onChange(of: shieldManager.selection) { newSelection in
            shieldManager.saveSelection(newSelection)
        }
        .onAppear {
            goalMinutes = Double(manager.preferences.dailyGoalMinutes)
            reportHour = Double(manager.preferences.reportHour)
            reportsEnabled = manager.preferences.dailyReportEnabled
        }
    }

    private func save() {
        var updated = manager.preferences
        updated.dailyGoalMinutes = Int(goalMinutes)
        updated.reportHour = Int(reportHour)
        updated.dailyReportEnabled = reportsEnabled
        manager.updatePreferences(updated)
    }
}
