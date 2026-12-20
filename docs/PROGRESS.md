# Progress — 2026-12-20

- [x] Phase 1: project foundation, shared JSON import, Kotlin/JVM engine and conformance tests.
- [x] Phase 1 CI: JVM tests pass; Android lint and debug APK assembly pass; merged manifest privacy gate passes.
- [ ] Phase 2: prefix typing, candidate ranking, local dictionary and undo.
- [ ] Phase 3–5: complete IME layouts, accessibility, setup/settings and dictionary manager.
- [ ] Phase 6: password/incognito hardening and physical-device QA.
- [ ] Phase 7: signed release and F-Droid metadata.
- [ ] Phase 8: community polish.
- Device, rotation, foldable and TalkBack validation remains unperformed.
- 2026-12-20: JVM conformance re-verified locally (18/18 shared vectors plus mode, custom-dictionary and protected-token tests) using Kotlin 2.2.10 compiler jars from the Gradle cache. Android lint/APK and device QA were not re-run locally: this environment has no Gradle, Android SDK or gradle wrapper.
