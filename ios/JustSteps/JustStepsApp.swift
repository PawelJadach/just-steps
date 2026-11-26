import SwiftUI

@main
struct JustStepsApp: App {
    @StateObject private var steps = StepStore()

    var body: some Scene {
        WindowGroup {
            HomeView()
                .environmentObject(steps)
                .preferredColorScheme(.light)
        }
    }
}
