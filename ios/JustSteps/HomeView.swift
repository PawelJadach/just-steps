import SwiftUI

struct HomeView: View {
    @EnvironmentObject private var steps: StepStore

    var body: some View {
        VStack(spacing: 16) {
            Text("Just Steps")
                .font(.largeTitle.weight(.bold))

            Text("Dzisiejsze kroki")
                .font(.headline)
                .foregroundStyle(.secondary)

            Text("\(steps.todaySteps)")
                .font(.system(size: 64, weight: .semibold, design: .rounded))
                .monospacedDigit()

            Text(steps.statusLabel)
                .font(.footnote)
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
                .padding(.horizontal)

            if steps.isMock {
                Button("Dodaj +100 (demo)") {
                    steps.addMockSteps(100)
                }
                .buttonStyle(.borderedProminent)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .padding()
        .onAppear { steps.start() }
    }
}

#Preview {
    HomeView()
        .environmentObject(StepStore())
}
