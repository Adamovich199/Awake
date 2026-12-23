import SwiftUI
import FamilyControls
import DayglassShared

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
                    .foregroundColor(DayglassColors.textPrimary)

                GlassCard {
                    HStack {
                        Text("Daily Goal")
                            .font(.headline)
                            .foregroundColor(DayglassColors.textPrimary)
                        Spacer()
                        Text(DayglassFormatters.formatMinutes(Int(goalMinutes)))
                            .font(.headline.weight(.bold))
                            .foregroundColor(DayglassColors.amber)
                    }
                    Slider(value: $goalMinutes, in: 60...600, step: 15) { _ in
                        save()
                    }
                    .tint(DayglassColors.amber)
                    Text("Updates your Screen Time monitoring milestones (50%, 80%, 100%, 125%).")
                        .font(.caption)
                        .foregroundColor(DayglassColors.textSecondary)
                }

                // Focus Shield (ManagedSettingsStore + FamilyActivityPicker)
                GlassCard {
                    HStack {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Focus Shield")
                                .font(.headline)
                                .foregroundColor(DayglassColors.textPrimary)
                            Text(shieldManager.selectedCountLabel)
                                .font(.caption)
                                .foregroundColor(shieldManager.isShieldActive ? DayglassColors.sage : DayglassColors.textSecondary)
                        }
                        Spacer()
                        Button("Choose Apps") {
                            showingPicker = true
                        }
                        .font(.caption.weight(.semibold))
                        .foregroundColor(DayglassColors.amber)
                    }

                    if shieldManager.isShieldActive {
                        Button {
                            shieldManager.clearShield()
                        } label: {
                            Text("End Focus Shield")
                                .font(.subheadline.weight(.semibold))
                                .foregroundColor(DayglassColors.rose)
                                .frame(maxWidth: .infinity)
                                .frame(height: 42)
                                .background(DayglassColors.surfaceElevated)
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
                                        .foregroundColor(DayglassColors.amber)
                                        .frame(maxWidth: .infinity)
                                        .frame(height: 38)
                                        .background(DayglassColors.surfaceElevated)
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
                                .foregroundColor(DayglassColors.textPrimary)
                            Text("Scheduled local reminder at your preferred time.")
                                .font(.caption)
                                .foregroundColor(DayglassColors.textSecondary)
                        }
                    }
                    .tint(DayglassColors.amber)
                    .onChange(of: reportsEnabled) { _ in save() }

                    Divider().background(DayglassColors.borderSubtle).padding(.vertical, 10)

                    HStack {
                        Text("Delivery time")
                            .font(.subheadline)
                            .foregroundColor(DayglassColors.textSecondary)
                        Spacer()
                        Text(DayglassFormatters.formatHourLabel(Int(reportHour)))
                            .font(.subheadline.weight(.semibold))
                            .foregroundColor(DayglassColors.amber)
                    }
                    Slider(value: $reportHour, in: 17...23, step: 1) { _ in
                        save()
                    }
                    .tint(DayglassColors.amber)

                    Button {
                        NotificationScheduler.sendTestDigest(
                            report: DayglassSampleData.sampleReport(goalMinutes: Int(goalMinutes))
                        )
                    } label: {
                        Text("Send preview notification now")
                            .font(.subheadline.weight(.semibold))
                            .foregroundColor(DayglassColors.amber)
                            .frame(maxWidth: .infinity)
                            .frame(height: 44)
                            .background(DayglassColors.surfaceElevated)
                            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                    }
                    .padding(.top, 10)
                }

                GlassCard {
                    Text("Home Screen Widget")
                        .font(.headline)
                        .foregroundColor(DayglassColors.textPrimary)
                        .padding(.bottom, 4)
                    Text("Long-press your iPhone Home Screen → tap + → search Dayglass Summary for small and medium live arc widgets.")
                        .font(.caption)
                        .foregroundColor(DayglassColors.textSecondary)
                }

                GlassCard {
                    Text("Screen Time Privacy")
                        .font(.headline)
                        .foregroundColor(DayglassColors.textPrimary)
                        .padding(.bottom, 6)
                    Text("Dayglass uses Apple's official FamilyControls & DeviceActivity frameworks. Individual app names remain strictly inside Apple's sandboxed report extension.")
                        .font(.caption)
                        .foregroundColor(DayglassColors.textSecondary)
                }
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
        }
        .background(DayglassColors.background.ignoresSafeArea())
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
