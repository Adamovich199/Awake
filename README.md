# Dayglass

> *See your day clearly.*

**Dayglass** is a native, privacy-first automatic screen time tracker and daily report companion built for **both Android and iOS**, sharing the exact same design tokens, Focus Score formula, Rhythm Archetypes, and JSON report schema.

## What's Inside

```
dayglass/
├── shared/
│   ├── design-tokens.json         # Warm Obsidian & Liquid Amber design tokens
│   ├── report-spec.md             # Unified Focus Score & Archetype specification
│   └── sample-daily-report.json   # Reference daily report payload
├── android/                       # Native Kotlin + Jetpack Compose + UsageStatsManager
│   └── app/src/main/java/app/dayglass/
└── ios/                           # Native Swift + SwiftUI + Screen Time API
    ├── project.yml                # XcodeGen spec for all 3 targets
    ├── DayglassShared/            # SwiftPM package (models, report engine, App Group store)
    ├── DayglassApp/               # Main SwiftUI app + ScreenTimeManager + Notifications
    ├── DayglassReportExtension/   # DeviceActivityReportExtension (live per-app data)
    └── DayglassMonitorExtension/  # DeviceActivityMonitor (background milestones & alerts)
```

## Key Features (Both Platforms)

- **Automatic On-Device Tracking**
  - **Android:** Queries `UsageStatsManager.queryEvents()` with a 2-hour lookback across midnight, properly merges overlapping intervals, counts unlocks (`KEYGUARD_HIDDEN`), slices sessions into 24 hourly buckets, and detects your longest screen-free break.
  - **iOS:** Uses Apple's official `FamilyControls`, `DeviceActivityReportExtension`, and `DeviceActivityMonitor` frameworks to read per-app activity directly inside Apple's privacy-preserving sandbox and trigger background milestone nudges.
- **Sweet Daily Report Card**
  - **Focus Score (0–100)** calculated identically on Android & iOS.
  - **Rhythm Archetype** (*Dawn Keeper*, *Deep Diver*, *Steady Flow*, *Busy Spark*, *Night Owl*, *Drift Day*, *Gentle Pause*).
  - Warm dynamic narrative comparing today against yesterday, peak hour, longest break, and a gentle actionable tip.
  - Scheduled nightly report notification (`WorkManager` on Android, `UNCalendarNotificationTrigger` + `DeviceActivityMonitor` on iOS).
  - Shareable text summary, JSON report export, and 7-day CSV export (Android).
- **Focus Shielding & Gentle App Pause**
  - **Android:** Periodic 15-minute `BudgetMonitorWorker` checks every app's daily budget and fires deduplicated 80% / 100% pause notifications with a one-tap **Snooze 15m** action (`FocusShieldActionReceiver`), plus a **Deep Focus Pause** (25m / 45m / 60m) card on Today.
  - **iOS:** Uses Apple's official `FamilyActivityPicker` and `ManagedSettingsStore` (`FocusShieldManager`) to shield distracting apps during Focus Pauses and automatically when you hit 100% of your daily goal (resetting every morning).
- **Home Screen Widgets**
  - **Android:** `DayglassWidgetProvider` renders a crisp obsidian & amber Dayglass arc bitmap directly in `RemoteViews` with live total time, archetype, Focus Score, and streak.
  - **iOS:** `DayglassWidgetExtension` (WidgetKit `.systemSmall` & `.systemMedium`) reads shared App Group data for live progress at a glance.
- **100% Private Local Storage**
  - Android persists historical reports locally in SQLite (`dayglass.db`) — zero external servers.
  - iOS keeps per-app names strictly inside Apple's `DeviceActivityReportExtension` sandbox and shares only preferences & threshold milestones via App Group `group.app.dayglass.shared`.

## Running the Android App

Requirements: Android Studio (Koala or newer), JDK 17/21, Android SDK 35.

```bash
cd android
gradle testDebugUnitTest      # Run UsageSessionAggregator & DailyReportGenerator tests
gradle assembleDebug          # Build debug APK
```

On first launch:
1. Tap **Grant Usage Access** and toggle **Dayglass** on in Android Settings → *Special app access* → *Usage access*.
2. Return to Dayglass — your real daily screen time, per-app breakdown, 24-hour rhythm, and Daily Report Card appear automatically.
3. On Android 13+, enable **Nightly Report Digest** in **Tune** to allow scheduled report notifications.

## Running the iOS App

See [ios/README.md](ios/README.md) for XcodeGen generation, Apple Family Controls entitlement setup, App Group signing, and testing on a physical iPhone vs Simulator.
