# QA checklist

## Automated (CI)

- [x] JVM conformance green (`:translit-core:test`)
- [x] IME policy tests green (`:ime:test`)
- [x] Android lint green (`:app:lint`)
- [x] Merged manifest has no INTERNET (CI gate)
- [x] Debug APK + AAB build (`:app:assembleDebug :app:bundleDebug`)
- [x] Unsigned optimized release APK + AAB package build (`:app:assembleRelease :app:bundleRelease`)
- [ ] Signed release build + signature verification (requires configured GitHub upload-key secrets; not yet run)

## Device (must complete before Play submission)

- [ ] Install and test on Android 7+ (minSdk 24) and a current Android version
- [ ] Enable/select keyboard; type `ma ghar jaanchu` → `म घर जान्छु`
- [ ] Candidates: type `ghar`, tap `घरमा`; backspace through a word
- [ ] Shift: `maM` → `मं`, `maH` → `मः`; symbols layer; EN toggle
- [ ] Password, visible-password, PIN, incognito and numeric fields stay English
- [ ] Editor actions: search/send/done buttons work; enter without action inserts newline
- [ ] Hardware keyboard: letters, space, enter, backspace
- [ ] Rotation, tablet/foldable, dark theme, TalkBack key navigation
- [ ] Native-speaker review of Nepali UI strings and dictionary spellings
- [ ] Signed release verification on device (install release APK)
