# Changelog

## 0.4.0 — 2026-12-31
- License: now source-available proprietary (© 2026 Khemraj Bhattarai, all rights reserved); releases up to v0.3.0 stay MIT. Package metadata, SPDX headers, README and footer updated.
- New: premium About dialog (glass, animated version, developer branding, license, update history).
- New: personal dictionary export/import as JSON with strict validation (limits, no markup), unit-tested.
- New: history of the last 10 copied/saved outputs with one-tap restore.
- New: Tab accepts the first suggestion, Ctrl/Cmd+Enter copies, Esc closes dialogs.
- New: output font size A−/A+ (remembered); Share button where the browser supports it.
- New: update history recorded when update popups appear.
- Accessibility: skip link, visible focus rings.
- Desktop: single-instance lock and remembered window size.
- Version 0.4.0 (versionCode 6).

## 0.3.0 — 2026-12-30
- New: update popup (GitHub Releases API, skip version), offline/online notice with retry, web reload popup.
- Release assets are direct app files, no zips.
- Fit checked 360–1366px.

## 0.2.0 — 2026-12-29
- New: **KRB web keyboard** (`web/`), an offline PWA with a JavaScript port of the Kotlin engine that reads the same shared JSON. It passes all 18 shared vectors plus strict/lenient, custom-dictionary and protected-token checks (`node web/test/conformance.mjs`, now a CI job).
- New: soft-3D "Himalayan dawn" UI with pointer tilt on cards, raised 3D keys showing the Devanagari each key makes, live output, word suggestions from the shared dictionary, a personal dictionary kept on the device, copy and save-as-.txt, Nepali/English UI, light/dark theme. Motion is off under prefers-reduced-motion.
- New: desktop apps for Windows, macOS and Linux (`desktop/`, Electron) wrapping the web keyboard with all network requests blocked.
- New: release workflow builds Android (installable debug-signed preview APK, plus unsigned release APK), web zip, and Windows/macOS/Linux installers, then publishes one GitHub Release with SHA256SUMS.
- Branding: owner's KRB logo as the Android launcher icon, web favicon/PWA icons and desktop icon; "KRB · Khemraj Bhattarai · Khemraj73@gmail.com" in the app footers.
- Perf: the engine prepares its longest-first token order once (from PR #2).
- Bundled Noto Sans Devanagari (SIL OFL 1.1) so Devanagari renders on every desktop.
- Version 0.2.0 (versionCode 4).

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
