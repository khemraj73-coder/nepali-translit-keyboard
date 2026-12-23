// SPDX-License-Identifier: MIT
import SwiftUI

@main
struct NepaliTranslitApp: App {
    var body: some Scene {
        WindowGroup {
            VStack(spacing: 18) {
                Image(systemName: "character.bubble.fill").font(.system(size: 48)).foregroundStyle(.tint)
                Text("नेपाली Transliteration Keyboard").font(.title2.bold())
                Text("Roman Nepali टाइप गर्नुहोस् र नेपालीमा लेख्नुहोस्।").multilineTextAlignment(.center)
                Text("Enable the keyboard in Settings → General → Keyboard → Keyboards → Add New Keyboard.")
                    .font(.footnote).foregroundStyle(.secondary).multilineTextAlignment(.center)
                Text("Offline • No tracking • No network access").font(.caption).foregroundStyle(.secondary)
            }.padding(28)
        }
    }
}
