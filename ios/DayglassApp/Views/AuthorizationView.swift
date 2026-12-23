import SwiftUI
import DayglassShared

struct AuthorizationView: View {
    @EnvironmentObject private var manager: ScreenTimeManager

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Spacer()

            ZStack {
                RoundedRectangle(cornerRadius: 20, style: .continuous)
                    .fill(
                        LinearGradient(
                            colors: [DayglassColors.amber, DayglassColors.coral],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
                    .frame(width: 64, height: 64)
                Image(systemName: "hourglass")
                    .font(.system(size: 30, weight: .semibold))
                    .foregroundColor(DayglassColors.background)
            }

            Spacer().frame(height: 24)

            Text("Welcome to\nDayglass.")
                .font(.system(size: 42, weight: .bold, design: .rounded))
                .foregroundColor(DayglassColors.textPrimary)

            Spacer().frame(height: 12)

            Text("Your calm, automatic iPhone screen time companion. Authorize Apple Screen Time once so Dayglass can measure per-app activity and deliver your nightly report.")
                .font(.subheadline)
                .foregroundColor(DayglassColors.textSecondary)

            Spacer().frame(height: 24)

            GlassCard {
                VStack(alignment: .leading, spacing: 16) {
                    featureRow(icon: "chart.bar.xaxis", title: "Real Screen Time API", body: "Uses Apple FamilyControls & DeviceActivityReportExtension for accurate per-app tracking.")
                    featureRow(icon: "sparkles", title: "Sweet nightly report cards", body: "Background DeviceActivityMonitor tracks your daily goals and wakes you with calm recaps.")
                    featureRow(icon: "lock.shield", title: "Private inside Apple's sandbox", body: "Per-app names never leave Apple's protected report extension.")
                }
            }

            if let error = manager.authorizationError {
                Text(error)
                    .font(.caption)
                    .foregroundColor(DayglassColors.rose)
                    .padding(.top, 12)
            }

            Spacer()

            Button {
                Task { await manager.requestAuthorization() }
            } label: {
                Text("Enable Screen Time Access")
                    .font(.headline)
                    .foregroundColor(DayglassColors.background)
                    .frame(maxWidth: .infinity)
                    .frame(height: 54)
                    .background(DayglassColors.amber)
                    .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
            }

            #if targetEnvironment(simulator)
            Button {
                manager.enableSimulatorPreview()
            } label: {
                Text("Preview with Sample Data (Simulator)")
                    .font(.subheadline.weight(.medium))
                    .foregroundColor(DayglassColors.textPrimary)
                    .frame(maxWidth: .infinity)
                    .frame(height: 46)
                    .background(DayglassColors.surfaceElevated)
                    .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
            }
            .padding(.top, 10)
            #endif
        }
        .padding(.horizontal, 24)
        .padding(.vertical, 32)
        .background(DayglassColors.background.ignoresSafeArea())
    }

    private func featureRow(icon: String, title: String, body: String) -> some View {
        HStack(alignment: .top, spacing: 12) {
            Image(systemName: icon)
                .font(.system(size: 16, weight: .semibold))
                .foregroundColor(DayglassColors.amber)
                .frame(width: 34, height: 34)
                .background(DayglassColors.amber.opacity(0.14))
                .clipShape(Circle())
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.subheadline.weight(.semibold))
                    .foregroundColor(DayglassColors.textPrimary)
                Text(body)
                    .font(.caption)
                    .foregroundColor(DayglassColors.textSecondary)
            }
        }
    }
}
