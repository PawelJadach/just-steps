import SwiftUI

struct HomeView: View {
    @EnvironmentObject private var steps: StepStore

    var body: some View {
        VStack(spacing: 16) {
            JustepsMark(size: 40)

            Text("Dzisiejsze kroki. Nic więcej.")
                .font(JustepsFont.display(18, weight: .bold))
                .foregroundStyle(JustepsColor.primary)
                .multilineTextAlignment(.center)

            Text("Dzisiejsze kroki")
                .font(JustepsFont.body(16, weight: .semibold))
                .foregroundStyle(JustepsColor.muted)

            Text("\(steps.todaySteps)")
                .font(JustepsFont.display(64, weight: .bold))
                .foregroundStyle(JustepsColor.ink)
                .monospacedDigit()

            Text(steps.statusLabel)
                .font(JustepsFont.body(13))
                .foregroundStyle(JustepsColor.muted)
                .multilineTextAlignment(.center)
                .padding(.horizontal)

            if steps.isMock {
                Button("Dodaj +100 (demo)") {
                    steps.addMockSteps(100)
                }
                .buttonStyle(.borderedProminent)
                .tint(JustepsColor.primary)
                .font(JustepsFont.body(15, weight: .semibold))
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
