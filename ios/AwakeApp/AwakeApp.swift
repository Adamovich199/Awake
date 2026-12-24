import SwiftUI
import AwakeShared

@main
struct AwakeApp: App {
    @StateObject private var store = AwakeDemoStore()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(store)
                .preferredColorScheme(.dark)
        }
    }
}
