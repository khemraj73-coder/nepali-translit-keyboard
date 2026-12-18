# Final report — 2026-12-14

> Superseded by CHANGELOG 1.0.0 (2026-12-18): full IME rewrite, signed
> release pipeline and Play assets. This file is kept as a historical record.

## Delivered
- Multi-module Android project: pure Kotlin/JVM translit-core, Android IME library and Compose setup app.
- Shared mapping.json, dictionary.json and orthography_corrections.json imported from nepali-translit, with upstream attribution and MIT notices preserved.
- Kotlin transliteration port with longest-match tokenization, dictionary-first lookup, strict/lenient suffix handling, orthography corrections, locative fusion and user dictionary precedence.
- 18 regression vectors and JVM tests for conformance, mode behavior, protected content and custom dictionary.
- Initial InputMethodService and custom Canvas keyboard; setup/test activity.
- No-INTERNET source/merged-manifest CI gate and allowBackup=false.
- GitHub Actions debug APK artifact.

## Verification
- JVM: PASS. All 18 shared vectors and the additional mode/custom-dictionary/protected-token tests pass.
- Android: PASS. `:app:lint` and `:app:assembleDebug` pass.
- Privacy: PASS. No INTERNET permission in source or merged manifest; automatic backup disabled.
- Debug APK artifact: `keyboard-debug-apk`, workflow run 49214973021.
- Local environment: JDK 21 and Kotlin compiler present; Gradle and Android SDK absent locally. CI used JDK 17, Gradle 9.6.0 and Android SDK Platform 36.
- Target SDK is 37 (Android 17 stable). Compile SDK is 36 because the SDK repository available to CI did not expose the API 37 platform package.
- No physical Android device or emulator QA was performed. Performance has not been benchmarked.

## Partial / not done
Prefix composition refinements, candidate strip/ranking, personal dictionary UI and persistence, undo conversion, Traditional Nepali layout, English layout switching, symbol/number layers, alternates, Nepali digits, haptics/sound, themes, import/export, one-handed/tablet layouts, hardware-keyboard handling, selection changes, complete IME action handling, TalkBack audit and rotation/foldable tests remain incomplete. The initial keyboard view is a functional source preview, not a polished full-featured keyboard. No signed APK or stable public release was created.

## Human review
- Native-speaker review of all Nepali UI and dictionary spellings.
- Verify traditional Nepali layout against two independent references.
- Confirm app name/trademark and application ID.
- Test password, visible-password, incognito and NO_PERSONALIZED_LEARNING behavior on real devices.
- Review Play/F-Droid keyboard privacy disclosures and signing-key custody.
- Run TalkBack, hardware keyboard, rotation, foldable and tablet tests.

## Build / install
Install JDK 17+, Gradle 9.6.0 and Android SDK Platform 36. Run:
```sh
gradle :translit-core:test :app:lint :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
Then open the app, enable the keyboard in Android Input Method settings, select it and try the test field.

## Sync shared data
```sh
python tools/sync-from-translit.py /path/to/nepali-translit
```
Or pass the upstream git URL. Re-run JVM conformance tests after syncing.
