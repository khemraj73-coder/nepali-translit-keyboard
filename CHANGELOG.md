# Changelog

## 1.0.0 — 2026-12-18
- Full IME rewrite: candidate strip with dictionary completions, QWERTY +
  shift + symbols layers, English mode toggle, long-press backspace repeat,
  hardware keyboard support, selection handling, editor-action fallback.
- Password/PIN/numeric editors always use plain English passthrough
  (JVM-tested policy); incognito still transliterates because nothing is
  learned or stored.
- Setup app: enable/select status with correct picker, live test field with
  copy/clear, Strict/Lenient mode, vibration and theme settings, Nepali +
  English strings.
- Transliteration core: locale-safe lowercasing, precomputed token tables,
  `suggest()` prefix completions, pure `ComposingBuffer` (JVM-tested).
  Committed-word output remains byte-identical to upstream nepali-translit.
- Release pipeline: signed AAB + APK via GitHub Actions (Play App Signing
  upload key from secrets), R8 + resource shrinking, signature verification,
  GitHub Release publishing, version from git tag.
- Play assets: adaptive icon, feature graphic, phone screenshots, EN/NE
  listings, changelogs, fastlane supply lanes, F-Droid metadata, privacy
  policy page, `docs/PLAY_RELEASE.md` checklist.
- Privacy: no INTERNET permission (source + merged-manifest CI gates),
  backup and data-extraction rules exclude settings, no learning ever.

## 0.1.0 — 2026-12-14
- Shared Kotlin/JVM engine and 18 regression vectors.
- Initial Android InputMethodService and Canvas keyboard.
- Setup/test screen and privacy CI checks.
- JVM conformance, Android lint and debug APK CI passed.
