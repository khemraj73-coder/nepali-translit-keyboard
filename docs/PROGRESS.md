# Progress

- [x] Phase 1: project foundation, shared JSON import, Kotlin/JVM engine and conformance tests.
- [x] Phase 1 CI: JVM tests pass; Android lint and debug APK assembly pass; merged manifest privacy gate passes.
- [ ] Phase 2: prefix typing, candidate ranking, local dictionary and undo.
- [ ] Phase 3–5: complete IME layouts, accessibility, setup/settings and dictionary manager.
- [ ] Phase 6: password/incognito hardening and physical-device QA.
- [ ] Phase 7: signed release and F-Droid metadata.
- [ ] Phase 8: community polish.
- Device, rotation, foldable and TalkBack validation remains unperformed.
- 2026-12-20: JVM conformance re-verified locally (18/18 shared vectors plus mode, custom-dictionary and protected-token tests) using Kotlin 2.2.10 compiler jars from the Gradle cache.
- 2026-12-20 (0.1.2): English subtype now commits Latin directly, and the Canvas keyboard measures four density-aware 56 dp rows. Full local Gradle build passed (`:translit-core:test :app:lint :app:assembleDebug`) with Gradle 9.9.2, AGP 9.4.0, JDK 17 and Android SDK Platform 36. Device QA still required.
- 2026-12-29 (0.2.0): Added web keyboard PWA (JS engine port, 18/18 vectors locally with Node 22), soft-3D UI checked in headless Chromium at 420x860 and 1280x900 (light and dark, zero console errors), Electron desktop app for Windows/macOS/Linux, multi-platform release workflow, KRB logo icons. Cherry-picked PR #2 (token-order cache).
  - Blocked: the Hark GitHub App cannot write to this repo (push and PR merge return 403), so this work is committed on the local `daily/2026-12-29` branch and not yet pushed. Once the owner adds this repo to the Hark GitHub App, push the branch, open the PR, wait for CI, squash-merge, tag v0.2.0.
  - PR #5 (release assets) is superseded by the new release workflow; PR #3 conflicts with 0.1.2 Canvas changes and needs a rebase; PR #6 (native iOS keyboard) has a failing iOS job.

- 2026-12-30 (0.3.0): update popup (Releases API, skip version), offline/online notice with backoff, web SW reload popup, no zips in Release, fit verified at 360/412/768/1366 with zero console errors.

- 2026-12-31 (0.4.0): proprietary license, About, dictionary import/export, history, shortcuts, font size, single-instance desktop. Playwright 360/420/1280 light+dark, zero console errors; conformance + dictio tests pass.

| Platform | Status |
|---|---|
| Android | partial (IME + preview APK, device QA pending) |
| Web | full (PWA, offline) |
| Windows/macOS/Linux | full (Electron, unsigned) |
| iOS | none (no IPA yet) |

## Next steps
1. iOS: Capacitor wrapper or fix PR #6 for an unsigned .ipa.
2. electron-updater (latest*.yml now published) for in-place install.
3. GitHub Pages deploy of web/, link in README.
4. Android: update popup with direct APK install; 3D Canvas keyboard + suggestion strip.
5. Rebase PR #3; 3D app icon review.
