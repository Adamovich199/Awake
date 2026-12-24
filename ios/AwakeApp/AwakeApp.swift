import SwiftUI
import AwakeShared

@main
struct AwakeApp: App {
    @StateObject private var screenTimeManager = ScreenTimeManager()
    @StateObject private var shieldManager = FocusShieldManager()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(screenTimeManager)
                .environmentObject(shieldManager)
                .preferredColorScheme(.dark)
                .onAppear {
                    screenTimeManager.refreshStatus()
                }
        }
    }
}
