# Nepali Translit Keyboard

**Created and maintained by Khemraj Bhattarai** · नेपाली ट्रान्सलिट कीबोर्ड

Offline-first Android IME that shares mapping, dictionary and orthography data with [nepali-translit](https://github.com/khemraj73-coder/nepali-translit).

## Current status

The JVM conformance suite, Android lint and debug APK build pass in GitHub Actions. The APK is available as the `keyboard-debug-apk` artifact on the [main CI run](https://github.com/khemraj73-coder/nepali-translit-keyboard/actions/runs/49215215597). This is an early preview, not a stable public release.

## Platforms

| Platform | What | Where |
|---|---|---|
| Android | System keyboard (IME) + setup app | `app/`, `ime/` |
| Web | Offline PWA keyboard with soft-3D UI | `web/` (open `web/index.html` through any static server) |
| Windows · macOS · Linux | Desktop app (Electron) over the web keyboard | `desktop/` (`npm install && npm start`) |
| iOS | In progress (native keyboard extension, PR #6) | — |

Tagged releases attach the Android APK, the web zip and the desktop installers, with SHA256SUMS.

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

Source-available, proprietary: Copyright (c) 2026 Khemraj Bhattarai. All rights reserved. See [LICENSE](LICENSE). Releases up to v0.3.0 remain MIT.

---

Created and maintained by Khemraj Bhattarai.
