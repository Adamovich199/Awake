import Foundation
import FamilyControls
import ManagedSettings
import DayglassShared

/// Manages gentle app shielding via Apple's official ManagedSettingsStore & FamilyActivityPicker.
@MainActor
final class FocusShieldManager: ObservableObject {
    @Published var selection = FamilyActivitySelection()
    @Published var isShieldActive: Bool = false
    @Published var focusEndsAt: Date?

    private let store = ManagedSettingsStore(named: .init("dayglass.focus.shield"))
    private let sharedDefaults = UserDefaults(suiteName: AppGroupStore.suiteName) ?? .standard
    private let selectionKey = "dayglass_shield_selection"
    private let activeKey = "dayglass_shield_active"
    private let endsAtKey = "dayglass_shield_ends_at"

    init() {
        loadSelection()
        isShieldActive = sharedDefaults.bool(forKey: activeKey)
        let ts = sharedDefaults.double(forKey: endsAtKey)
        if ts > Date().timeIntervalSince1970 {
            focusEndsAt = Date(timeIntervalSince1970: ts)
        } else {
            focusEndsAt = nil
            if isShieldActive { clearShield() }
        }
    }

    func saveSelection(_ newSelection: FamilyActivitySelection) {
        selection = newSelection
        if let data = try? PropertyListEncoder().encode(newSelection) {
            sharedDefaults.set(data, forKey: selectionKey)
        }
    }

    private func loadSelection() {
        guard let data = sharedDefaults.data(forKey: selectionKey),
              let decoded = try? PropertyListDecoder().decode(FamilyActivitySelection.self, from: data) else {
            return
        }
        selection = decoded
    }

    func startFocusPause(minutes: Int) {
        let ends = Date().addingTimeInterval(TimeInterval(max(5, minutes) * 60))
        focusEndsAt = ends
        isShieldActive = true
        sharedDefaults.set(true, forKey: activeKey)
        sharedDefaults.set(ends.timeIntervalSince1970, forKey: endsAtKey)

        store.shield.applications = selection.applicationTokens.isEmpty ? nil : selection.applicationTokens
        store.shield.applicationCategories = selection.categoryTokens.isEmpty
            ? nil
            : .specific(selection.categoryTokens)
        AppGroupStore.shared.recordMilestone(thresholdMinutes: 0, label: "Focus Shield (\(minutes)m)")
    }

    func clearShield() {
        store.shield.applications = nil
        store.shield.applicationCategories = nil
        isShieldActive = false
        focusEndsAt = nil
        sharedDefaults.set(false, forKey: activeKey)
        sharedDefaults.set(0.0, forKey: endsAtKey)
    }

    var selectedCountLabel: String {
        let apps = selection.applicationTokens.count
        let cats = selection.categoryTokens.count
        if apps == 0 && cats == 0 { return "No apps selected" }
        return "\(apps) apps · \(cats) categories"
    }
}
