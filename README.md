# Nepali Translit Keyboard

**Created and maintained by Khemraj Bhattarai** · नेपाली ट्रान्सलिट कीबोर्ड

Offline-first Android IME that converts Roman Nepali into Devanagari as you
type. It shares mapping, dictionary and orthography data with
[nepali-translit](https://github.com/khemraj73-coder/nepali-translit), and
committed-word output is byte-identical to the upstream engine.

![Screenshot](fastlane/metadata/android/en-US/images/phoneScreenshots/1_en-US.png)
![Screenshot](fastlane/metadata/android/en-US/images/phoneScreenshots/2_en-US.png)

## Features

- Live transliteration with candidate strip and dictionary completions
- Full keyboard: QWERTY, shift (uppercase M/H markers), symbols layer,
  long-press backspace repeat, hardware keyboard support
- English mode toggle; password/PIN/numeric fields always stay plain English
- Strict and Lenient modes, locative fusion (`ghar ma` → `घरमा`)
- Light/dark/system themes, key vibration toggle
- No INTERNET permission, no ads, no tracking, nothing learned or stored

## Status

Production-ready code (v1.0.0). JVM conformance tests, IME unit tests, Android
lint and debug/release builds run in GitHub Actions; the release workflow
produces a signed AAB + APK. Physical-device QA is tracked in
`docs/QA_CHECKLIST.md` and must be completed before Play submission — see
`docs/PLAY_RELEASE.md`.

## Install

Download the APK from the latest
[GitHub Release](https://github.com/khemraj73-coder/nepali-translit-keyboard/releases)
(or build locally, below), install it, then:

1. Open the app → **1. Enable keyboard** (Android Settings).
2. **2. Select keyboard** and pick *नेपाली ट्रान्सलिट कीबोर्ड*.
3. Type `ma ghar jaanchu` anywhere — you get `म घर जान्छु`.

## Build

Install JDK 17+, Gradle 9.6.0 and Android SDK Platform 36. Run:

```sh
gradle :translit-core:test :ime:test :app:lint :app:assembleDebug :app:bundleDebug
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`.
For a signed release, see `docs/RELEASING.md`.

## Shared engine

Run `python tools/sync-from-translit.py /path/to/nepali-translit` to refresh
the canonical JSON. The Kotlin conformance suite covers all shared regression
vectors plus upstream edge cases (nasal markers, punctuation, locatives).

## Privacy

No INTERNET permission, analytics, tracking or cloud service. A keyboard can
observe text typed into editors; use caution with sensitive content. Password
fields always use plain English. See `PRIVACY.md`.

## Contact

Khemraj Bhattarai · [Khemraj73@gmail.com](mailto:Khemraj73@gmail.com)

MIT licensed. Provided as-is without warranty.

---

Created and maintained by Khemraj Bhattarai.
