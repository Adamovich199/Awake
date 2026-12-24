import SwiftUI
import UserNotifications
import AwakeShared

struct SettingsView: View {
    @EnvironmentObject private var store: AwakeDemoStore
    @State private var goalMinutes: Double = 240
    @State private var reportHour: Double = 21
    @State private var reportsEnabled: Bool = true
    @State private var alertStatus: String?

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
                    Text("Updates your live Focus Score, ring goal, and Daily Report card.")
                        .font(.caption)
                        .foregroundColor(AwakeColors.textSecondary)
                }

                GlassCard {
                    Toggle(isOn: $reportsEnabled) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Nightly Report Digest")
                                .font(.headline)
                                .foregroundColor(AwakeColors.textPrimary)
                            Text("Real iOS local notification at your chosen evening time.")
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
                        Task {
                            let granted = (try? await UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound])) ?? false
                            if granted {
                                NotificationScheduler.sendTestDigest(report: store.currentReport)
                                alertStatus = "Sent! Check your notification banner."
                            } else {
                                alertStatus = "Enable notifications for Awake in iPhone Settings."
                            }
                        }
                    } label: {
                        Text("Send test notification now")
                            .font(.subheadline.weight(.semibold))
                            .foregroundColor(AwakeColors.amber)
                            .frame(maxWidth: .infinity)
                            .frame(height: 44)
                            .background(AwakeColors.surfaceElevated)
                            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                    }
                    .padding(.top, 10)

                    if let status = alertStatus {
                        Text(status)
                            .font(.caption)
                            .foregroundColor(AwakeColors.sage)
                            .padding(.top, 6)
                    }
                }

                GlassCard {
                    Text("About This Free-ID Build")
                        .font(.headline)
                        .foregroundColor(AwakeColors.textPrimary)
                        .padding(.bottom, 6)
                    Text("This `free-demo` branch runs on a free Apple ID (Personal Team) without requiring paid Family Controls or App Group entitlements. Automatic per-app Screen Time tracking lives on the `main` branch when you're ready for a paid Apple Developer Program account.")
                        .font(.caption)
                        .foregroundColor(AwakeColors.textSecondary)
                }
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
        }
        .background(AwakeColors.background.ignoresSafeArea())
        .onAppear {
            goalMinutes = Double(store.preferences.dailyGoalMinutes)
            reportHour = Double(store.preferences.reportHour)
            reportsEnabled = store.preferences.dailyReportEnabled
        }
    }

    private func save() {
        var updated = store.preferences
        updated.dailyGoalMinutes = Int(goalMinutes)
        updated.reportHour = Int(reportHour)
        updated.dailyReportEnabled = reportsEnabled
        store.updatePreferences(updated)
    }
}
