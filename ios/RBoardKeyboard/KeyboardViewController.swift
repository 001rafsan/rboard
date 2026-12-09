import UIKit
import SwiftUI
import AudioToolbox

final class KeyboardViewController: UIInputViewController {
    private let haptic = UIImpactFeedbackGenerator(style: .light)

    override func viewDidLoad() {
        super.viewDidLoad()
        haptic.prepare()

        let isSecure = textDocumentProxy.isSecureTextEntry == true
        let rootView = RBoardiOSKeyboardView(
            isSecureField: isSecure,
            onInsert: { [weak self] text in
                self?.haptic.impactOccurred()
                AudioServicesPlaySystemSound(1104)
                self?.textDocumentProxy.insertText(text)
            },
            onDelete: { [weak self] in
                self?.haptic.impactOccurred()
                AudioServicesPlaySystemSound(1155)
                self?.textDocumentProxy.deleteBackward()
            },
            onNextKeyboard: { [weak self] in
                self?.advanceToNextInputMode()
            }
        )

        let host = UIHostingController(rootView: rootView)
        host.view.translatesAutoresizingMaskIntoConstraints = false
        host.view.backgroundColor = .clear
        addChild(host)
        view.addSubview(host.view)
        NSLayoutConstraint.activate([
            host.view.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            host.view.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            host.view.topAnchor.constraint(equalTo: view.topAnchor),
            host.view.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])
        host.didMove(toParent: self)
    }
}

struct RBoardiOSKeyboardView: View {
    let isSecureField: Bool
    let onInsert: (String) -> Void
    let onDelete: () -> Void
    let onNextKeyboard: () -> Void

    @State private var isAvro = true
    @State private var buffer = ""

    private let rows = [
        ["q","w","e","r","t","y","u","i","o","p"],
        ["a","s","d","f","g","h","j","k","l"],
        ["z","x","c","v","b","n","m"]
    ]

    var body: some View {
        VStack(spacing: 6) {
            HStack {
                Text(isSecureField ? "🛡 SECURE" : (isAvro ? "অভ্র" : "EN"))
                    .font(.system(size: 12, weight: .bold, design: .monospaced))
                    .foregroundColor(RBoardPalette.softLilac)
                Spacer()
                if !isSecureField {
                    ForEach(AvroPhoneticEngine.suggestions(for: buffer), id: \.self) { word in
                        Button(word) {
                            commit(word + " ")
                        }
                        .font(.system(size: 14, weight: .medium, design: .monospaced))
                        .foregroundColor(.white)
                        .padding(.horizontal, 6)
                    }
                }
                Spacer()
                Button("🌐") { isAvro.toggle(); buffer = "" }
            }
            .padding(.horizontal, 8)
            .frame(height: 32)

            ForEach(Array(rows.enumerated()), id: \.offset) { rIdx, row in
                HStack(spacing: 5) {
                    if rIdx == 2 {
                        keyButton("⇧", bg: RBoardPalette.softLilac, fg: RBoardPalette.deepPurple, width: 42) {}
                    }
                    ForEach(Array(row.enumerated()), id: \.offset) { cIdx, ch in
                        let (bg, fg) = RBoardPalette.keycapColors(row: rIdx, col: cIdx)
                        keyButton(ch, bg: bg, fg: fg) {
                            if isAvro && !isSecureField {
                                buffer.append(ch)
                            } else {
                                onInsert(ch)
                            }
                        }
                    }
                    if rIdx == 2 {
                        keyButton("⌫", bg: RBoardPalette.pureWhite, fg: RBoardPalette.deepPurple, width: 42) {
                            if !buffer.isEmpty { buffer.removeLast() } else { onDelete() }
                        }
                    }
                }
            }

            HStack(spacing: 5) {
                keyButton("?123", bg: RBoardPalette.royalPlum, fg: .white, width: 52) { onNextKeyboard() }
                keyButton(isAvro ? "অভ্র • rboard" : "rboard • EN", bg: RBoardPalette.spacebar, fg: .white) {
                    if !buffer.isEmpty {
                        let out = AvroPhoneticEngine.suggestions(for: buffer).first ?? buffer
                        commit(out + " ")
                    } else {
                        onInsert(" ")
                    }
                }
                keyButton("↵", bg: RBoardPalette.royalPlum, fg: .white, width: 56) {
                    if !buffer.isEmpty { commit(AvroPhoneticEngine.transliterate(buffer)) }
                    onInsert("\n")
                }
            }
        }
        .padding(6)
        .background(RBoardPalette.obsidianBg)
    }

    private func commit(_ text: String) {
        onInsert(text)
        buffer = ""
    }

    private func keyButton(_ title: String, bg: Color, fg: Color, width: CGFloat? = nil, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 16, weight: .bold, design: .monospaced))
                .foregroundColor(fg)
                .frame(maxWidth: width ?? .infinity, minHeight: 44)
                .background(bg)
                .cornerRadius(9)
        }
    }
}
