import SwiftUI
import DayglassShared

struct RootView: View {
    @EnvironmentObject private var manager: ScreenTimeManager

    var body: some View {
        if manager.isAuthorized || manager.previewModeOnSimulator {
            TabView {
                TodayView()
                    .tabItem {
                        Label("Today", systemImage: "house.fill")
                    }
                ReportView()
                    .tabItem {
                        Label("Report", systemImage: "sparkles")
                    }
                HistoryView()
                    .tabItem {
                        Label("History", systemImage: "chart.bar.fill")
                    }
                SettingsView()
                    .tabItem {
                        Label("Tune", systemImage: "slider.horizontal.3")
                    }
            }
            .tint(DayglassColors.amber)
        } else {
            AuthorizationView()
        }
    }
}
