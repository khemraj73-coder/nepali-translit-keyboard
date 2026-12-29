# Decisions

- Application ID: io.github.khemraj73coder.translitkeyboard.
- Android 17 is the latest stable target API 37; targetSdk is 37. CI compiles against API 36 because sdkmanager did not publish API 37 in its available package index.
- AGP 9.4.0, Gradle 9.6.0, built-in Kotlin/KGP 2.2.10, Compose compiler plugin 2.2.10 and JDK 17.
- Android modules use AGP 9 built-in Kotlin; the separate pure JVM module uses Kotlin JVM.
- kotlinx.serialization parses canonical shared JSON resources.
- No network permission, analytics or telemetry.
- Prefix typing, candidate UI and learning are later extensions.
- 2026-12-29: Non-Android platforms share one web UI (`web/`) with a JavaScript engine port that reads the same JSON resources as `translit-core`; CI checks `web/data` stays byte-identical to the Kotlin resources and runs the shared vectors, so outputs cannot drift. Kotlin stays the Android engine.
- 2026-12-29: Windows/macOS/Linux ship as an Electron shell over the web keyboard (same approach as KRB Nepali Patro). The shell blocks every non-`app://` request; no updater, analytics or telemetry.
- 2026-12-29: Android release assets include a debug-signed preview APK because an unsigned release APK cannot be installed; no paid signing or store accounts.
- 2026-12-29: Noto Sans Devanagari (SIL OFL 1.1) is bundled for consistent Devanagari rendering, limited by unicode-range to Devanagari.
