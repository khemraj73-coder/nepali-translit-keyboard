# Nepali Translit Keyboard

**Created and maintained by Khemraj Bhattarai** · नेपाली ट्रान्सलिट कीबोर्ड

Offline-first Android IME that shares mapping, dictionary and orthography data with [nepali-translit](https://github.com/khemraj73-coder/nepali-translit).

## Current status

The JVM conformance suite, Android lint and debug APK build pass in GitHub Actions. The APK is available as the `keyboard-debug-apk` artifact on the latest [CI run](https://github.com/khemraj73-coder/nepali-translit-keyboard/actions/runs/49214973021). This is an early preview, not a stable public release.

## Privacy

No INTERNET permission, analytics, tracking or cloud service. Learned corrections are not implemented yet. A keyboard can observe text typed into editors; use caution with sensitive content and verify password behavior on your device.

## Build

Install JDK 17+, Gradle 9.6.0 and Android SDK Platform 36. Target SDK is Android 17 / API 37. Run:

```sh
gradle :translit-core:test :app:lint :app:assembleDebug
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Shared engine

Run `python tools/sync-from-translit.py /path/to/nepali-translit` to refresh the canonical JSON. The Kotlin conformance suite currently contains 18 shared regression vectors.

## Contact

Khemraj Bhattarai · [Khemraj73@gmail.com](mailto:Khemraj73@gmail.com)

MIT licensed. Provided as-is without warranty.

---

Created and maintained by Khemraj Bhattarai.
