# Changelog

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
