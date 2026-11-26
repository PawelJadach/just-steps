import SwiftUI

/// Minimal Justeps wordmark: Ju + stacked st/st + eps.
struct JustepsMark: View {
    var size: CGFloat = 36

    var body: some View {
        HStack(alignment: .center, spacing: 0) {
            Text("Ju")
                .font(.system(size: size, weight: .bold))
                .foregroundStyle(JustepsColor.ink)
            VStack(spacing: -2) {
                Text("st")
                Text("st")
            }
            .font(.system(size: size * 0.45, weight: .bold))
            .foregroundStyle(JustepsColor.primary)
            .padding(.horizontal, 2)
            Text("eps")
                .font(.system(size: size, weight: .bold))
                .foregroundStyle(JustepsColor.ink)
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("Justeps")
    }
}

#Preview {
    JustepsMark()
        .padding()
        .background(JustepsColor.bg)
}
