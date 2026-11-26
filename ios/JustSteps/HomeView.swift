import SwiftUI

struct HomeView: View {
    @EnvironmentObject private var steps: StepStore

    var body: some View {
        VStack(spacing: 16) {
            JustepsMark(size: 40)

            Text("Dzisiejsze kroki")
                .font(.headline)
                .foregroundStyle(JustepsColor.muted)

            Text("\(steps.todaySteps)")
                .font(.system(size: 64, weight: .semibold, design: .rounded))
                .foregroundStyle(JustepsColor.ink)
                .monospacedDigit()

            Text(steps.statusLabel)
                .font(.footnote)
                .foregroundStyle(JustepsColor.muted)
                .multilineTextAlignment(.center)
                .padding(.horizontal)

            if steps.isMock {
                Button("Dodaj +100 (demo)") {
                    steps.addMockSteps(100)
                }
                .buttonStyle(.borderedProminent)
                .tint(JustepsColor.primary)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .padding()
        .background(JustepsColor.bg.ignoresSafeArea())
        .onAppear { steps.start() }
    }
}

#Preview {
    HomeView()
        .environmentObject(StepStore())
}
