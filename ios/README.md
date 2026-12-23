# Dayglass for iOS (Screen Time API)

Dayglass iOS is built natively with **SwiftUI** and Apple's official Screen Time stack:

- **FamilyControls** (`AuthorizationCenter.shared.requestAuthorization(for: .individual)`)
- **DeviceActivityReportExtension** (`DayglassReportExtension`) — reads real per-app durations, pickups, categories, and hourly segments inside Apple's sandbox
- **DeviceActivityMonitor** (`DayglassMonitorExtension`) — runs in the background to record 50% / 80% / 100% / 125% goal milestones, apply optional `ManagedSettingsStore` Focus Shields at 100% goal, and send calm local notifications even when the app is closed
- **WidgetKit Extension** (`DayglassWidgetExtension`) — `.systemSmall` and `.systemMedium` Home Screen widgets showing today's Dayglass arc, Focus Score, and streak
- **App Groups** (`group.app.dayglass.shared`) — shares user preferences, shield selection, and milestone logs between all 4 targets

## Build Setup (macOS + Xcode 15.4+)

1. Install XcodeGen (optional, recommended):
   ```bash
   brew install xcodegen
   cd ios
   xcodegen generate
   open Dayglass.xcodeproj
   ```
2. Open **Signing & Capabilities** for all four targets (`DayglassApp`, `DayglassReportExtension`, `DayglassMonitorExtension`, `DayglassWidgetExtension`):
   - Select your **Apple Developer Team**.
   - Confirm each target has **App Groups (`group.app.dayglass.shared`)** enabled, and the app + Activity extensions have **Family Controls** enabled.
   - Update bundle identifiers (`app.dayglass`, `app.dayglass.report-extension`, `app.dayglass.monitor-extension`, `app.dayglass.widget-extension`) if needed so they are unique to your team.
3. **Important Apple Entitlement Note:**
   - The `com.apple.developer.family-controls` entitlement works for local development / personal signing once requested in the Apple Developer Portal (for App Store / TestFlight distribution, Apple requires submitting the Family Controls distribution entitlement request).
   - **Real Screen Time data requires a physical iPhone** running iOS 16+. On the iOS Simulator, tap **Preview with Sample Data (Simulator)** to explore the complete Dayglass UI using `DayglassSampleData`.

## Running Shared Unit Tests

`DayglassShared` is a standalone Swift Package:

```bash
cd ios/DayglassShared
swift test
```

## Privacy Note (Apple Sandbox Design)

By design, Apple does not allow the main app target to export raw per-app names out of `DeviceActivityReportExtension` to third-party servers. `TotalActivityView` renders your live per-app breakdown and Daily Report Card directly inside Apple's protected extension view, while `DayglassMonitorExtension` logs aggregate daily milestone thresholds into your App Group for background alerts.
