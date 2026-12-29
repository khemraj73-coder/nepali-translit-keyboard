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

## Next steps
1. Push daily/2026-12-29, CI green, squash merge, tag v0.2.0 and check every platform file is on the Release. Close PR #2/#5 as included.
2. iOS: fix PR #6 (native Swift keyboard extension) or add a Capacitor iOS wrapper of the web keyboard producing an unsigned IPA.
3. GitHub Pages deploy for the web keyboard (owner enables Pages with source "GitHub Actions"), then link it in README.
4. Android IME: bring the soft-3D look to the Canvas keyboard (raised keys, Devanagari hints, dark theme) and add a suggestion strip.
5. Rebase PR #3 (precomputed Canvas key labels) onto main.
