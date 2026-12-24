import Foundation
import UserNotifications
import AwakeShared

enum NotificationScheduler {
    private static let nightlyIdentifier = "awake.nightly.summary"

    static func requestAndSchedule(preferences: UserPreferences) async {
        let center = UNUserNotificationCenter.current()
        guard preferences.dailyReportEnabled else {
            center.removePendingNotificationRequests(withIdentifiers: [nightlyIdentifier])
            return
        }

        let granted = (try? await center.requestAuthorization(options: [.alert, .sound, .badge])) ?? false
        guard granted else { return }

        center.removePendingNotificationRequests(withIdentifiers: [nightlyIdentifier])

        let content = UNMutableNotificationContent()
        content.title = "Your Awake report is ready"
        content.body = "Tap to view today's Focus Score, rhythm archetype, top apps, and nightly nudge."
        content.sound = .default

        var comps = DateComponents()
        comps.hour = preferences.reportHour
        comps.minute = preferences.reportMinute

        let trigger = UNCalendarNotificationTrigger(dateMatching: comps, repeats: true)
        let request = UNNotificationRequest(identifier: nightlyIdentifier, content: content, trigger: trigger)
        try? await center.add(request)
    }

    static func sendTestDigest(report: DailyReport) {
        let content = UNMutableNotificationContent()
        content.title = "\(report.archetype.displayLabel) · \(AwakeFormatters.formatMinutes(report.totalMinutes))"
        content.body = "Score \(report.focusScore)/100 · \(report.headline)"
        content.sound = .default
        let request = UNNotificationRequest(
            identifier: "awake.preview.\(UUID().uuidString)",
            content: content,
            trigger: nil
        )
        UNUserNotificationCenter.current().add(request)
    }
}
