# Changelog

## 0.1.2 — 2026-12-20
- IME: the declared English subtype now switches to direct Latin pass-through instead of transliterating. Keys commit as typed with no composing text; password fields keep the same direct path, and subtype changes while the keyboard is open are handled.
- IME: the Canvas keyboard now implements `onMeasure`, deriving its height from four density-aware 56 dp rows (capped by an AT_MOST parent) instead of relying on the parent. Key text, padding and corner radii also scale with density.
- Version bump to 0.1.2 (versionCode 3).
- Verified locally: `:translit-core:test` (18/18 shared vectors plus mode, custom-dictionary, protected-token, locative and punctuation checks), `:app:lint` and `:app:assembleDebug` pass with Gradle 9.9.2, AGP 9.4.0, JDK 17 and Android SDK Platform 36. Device QA remains pending.

## 0.1.1 — 2026-12-20
- IME: Enter now performs the editor action in password fields instead of inserting the `↵` key label as text.
- Verified the JVM conformance suite locally with Kotlin 2.2.10: all 18 shared vectors, strict/lenient modes, user-dictionary precedence and protected-token pass-through.
- Docs: recorded which checks are verified where and corrected the CI run linked from the README.
- No change to transliteration output.

## 0.1.0 — 2026-12-14
- Shared Kotlin/JVM engine and 18 regression vectors.
- Initial Android InputMethodService and Canvas keyboard.
- Setup/test screen and privacy CI checks.
- JVM conformance, Android lint and debug APK CI passed.
- Full keyboard UX and device QA remain in progress.
