# QA checklist
- [x] JVM conformance green (local Kotlin 2.2.10 run, 2026-12-20: 18/18 shared vectors, strict/lenient, custom dictionary, protected tokens)
- [x] Android lint green (CI run 49215215597 on main, 2026-12-14)
- [x] Merged manifest has no INTERNET (CI privacy gate in the same run)
- [ ] Install and test Android 7+
- [ ] Password/incognito editor test
- [ ] Rotation, tablet and TalkBack
- [ ] Native-speaker review
- [ ] Signed release verification
