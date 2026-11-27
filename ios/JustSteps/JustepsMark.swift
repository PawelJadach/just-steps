import SwiftUI

/// Dual footprint symbol (Energy Green).
struct FootprintMark: View {
    var size: CGFloat = 36

    var body: some View {
        Canvas { context, canvasSize in
            let s = min(canvasSize.width, canvasSize.height)
            var transform = CGAffineTransform.identity
                .translatedBy(x: s / 2, y: s / 2)
                .rotated(by: -.pi / 7)
                .translatedBy(x: -s / 2, y: -s / 2)

            func oval(_ rect: CGRect) {
                let path = Path(ellipseIn: rect).applying(transform)
                context.fill(path, with: .color(JustepsColor.energy))
            }

            oval(CGRect(x: s * 0.22, y: s * 0.52, width: s * 0.22, height: s * 0.28))
            oval(CGRect(x: s * 0.18, y: s * 0.22, width: s * 0.28, height: s * 0.34))
            oval(CGRect(x: s * 0.56, y: s * 0.46, width: s * 0.22, height: s * 0.28))
            oval(CGRect(x: s * 0.52, y: s * 0.16, width: s * 0.28, height: s * 0.34))
        }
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
