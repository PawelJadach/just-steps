import SwiftUI

/// Footprint symbol from user brand boards (Energy Green).
struct FootprintMark: View {
    var size: CGFloat = 36

    var body: some View {
        Image("LogoMark")
            .resizable()
            .interpolation(.high)
            .scaledToFit()
            .frame(width: size, height: size)
            .accessibilityLabel("juststeps")
    }
}

/// Wordmark: just (white) + steps (energy).
struct JuststepsWordmark: View {
    var size: CGFloat = 22

    var body: some View {
        HStack(spacing: 0) {
            Text("just")
                .foregroundStyle(JustepsColor.ink)
            Text("steps")
                .foregroundStyle(JustepsColor.energy)
        }
        .font(JustepsFont.bold(size))
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("juststeps")
    }
}

#Preview {
    VStack(spacing: 20) {
        FootprintMark(size: 64)
        JuststepsWordmark()
    }
    .padding()
    .background(JustepsColor.bg)
}
