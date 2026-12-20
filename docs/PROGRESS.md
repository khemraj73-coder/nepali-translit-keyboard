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
