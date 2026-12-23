// SPDX-License-Identifier: MIT
import UIKit

final class KeyboardViewController: UIInputViewController {
    private var engine: NepaliTransliterator?
    private var composing = ""
    private let preview = UILabel()
    private let root = UIStackView()

    override func viewDidLoad() {
        super.viewDidLoad()
        engine = try? NepaliTransliterator(bundle: Bundle(for: KeyboardViewController.self))
        buildKeyboard()
    }

    private func buildKeyboard() {
        view.backgroundColor = UIColor.secondarySystemBackground
        root.axis = .vertical; root.spacing = 7; root.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(root)
        NSLayoutConstraint.activate([
            root.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 5),
            root.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -5),
            root.topAnchor.constraint(equalTo: view.topAnchor, constant: 8),
            root.bottomAnchor.constraint(equalTo: view.bottomAnchor, constant: -8)
        ])
        preview.textAlignment = .left; preview.font = .systemFont(ofSize: 17, weight: .medium)
        preview.textColor = .secondaryLabel; preview.text = "नेपाली keyboard"
        root.addArrangedSubview(preview)
        addRow(["q","w","e","r","t","y","u","i","o","p"])
        addRow(["a","s","d","f","g","h","j","k","l"])
        addRow(["⇧","z","x","c","v","b","n","m","⌫"])
        let bottom = UIStackView(); bottom.axis = .horizontal; bottom.spacing = 5; bottom.distribution = .fillProportionally
        bottom.addArrangedSubview(makeButton("🌐", action: #selector(nextKeyboard)))
        bottom.addArrangedSubview(makeButton("123", action: #selector(toggleSymbols)))
        bottom.addArrangedSubview(makeButton(",", action: #selector(insertComma)))
        bottom.addArrangedSubview(makeButton("space", action: #selector(insertSpace)))
        bottom.addArrangedSubview(makeButton("।", action: #selector(insertDanda)))
        bottom.addArrangedSubview(makeButton("⏎", action: #selector(insertReturn)))
        root.addArrangedSubview(bottom)
    }

    private func addRow(_ keys: [String]) {
        let row = UIStackView(); row.axis = .horizontal; row.spacing = 5; row.distribution = .fillEqually
        for key in keys {
            let button = makeButton(key, action: #selector(keyPressed(_:)))
            button.accessibilityLabel = key
            row.addArrangedSubview(button)
        }
        root.addArrangedSubview(row)
    }

    private func makeButton(_ title: String, action: Selector) -> UIButton {
        let button = UIButton(type: .system)
        button.setTitle(title, for: .normal); button.titleLabel?.font = .systemFont(ofSize: 17, weight: .medium)
        button.backgroundColor = .secondarySystemGroupedBackground
        button.layer.cornerRadius = 7
        button.heightAnchor.constraint(equalToConstant: 42).isActive = true
        button.addTarget(self, action: action, for: .touchUpInside)
        return button
    }

    @objc private func keyPressed(_ sender: UIButton) {
        guard let key = sender.currentTitle else { return }
        if key == "⌫" {
            if !composing.isEmpty { composing.removeLast(); updatePreview() }
            else { textDocumentProxy.deleteBackward() }
        } else if key == "⇧" { return }
        else { composing += key; updatePreview() }
    }

    private func updatePreview() {
        preview.text = composing.isEmpty ? "नेपाली keyboard" : (engine?.transliterate(composing) ?? composing)
    }

    private func commitComposition() {
        guard !composing.isEmpty else { return }
        textDocumentProxy.insertText(engine?.transliterate(composing) ?? composing)
        composing = ""; updatePreview()
    }

    @objc private func nextKeyboard() { advanceToNextInputMode() }
    @objc private func toggleSymbols() { commitComposition() }
    @objc private func toggleLanguage() {
        commitComposition()
        textDocumentProxy.insertText("")
    }
    @objc private func insertComma() { commitComposition(); textDocumentProxy.insertText(",") }
    @objc private func insertSpace() { commitComposition(); textDocumentProxy.insertText(" ") }
    @objc private func insertDanda() { commitComposition(); textDocumentProxy.insertText("।") }
    @objc private func insertReturn() { commitComposition(); textDocumentProxy.insertText("\n") }

    override func textWillChange(_ textInput: UITextInput?) { super.textWillChange(textInput) }
    override func textDidChange(_ textInput: UITextInput?) { super.textDidChange(textInput) }
}
