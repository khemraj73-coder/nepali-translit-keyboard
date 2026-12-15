# Nepali Translit Keyboard — Android IME Performance Plan

**Status:** Static source audit completed; profiling and implementation pending.  
**Branch:** `perf/ime-latency-memory-audit`  
**Architecture:** Kotlin Android IME, shared transliteration core and Compose setup app.

## Preserve the native keyboard design

Keep the Android Input Method Service and local Kotlin transliteration engine. The keyboard is an IME, not merely a normal Compose app; latency, lifecycle and privacy behavior while attached to third-party editors are the critical acceptance areas. Keep the app offline and without INTERNET permission.

## Source audit

- The setup activity uses Compose and calls the shared transliteration engine for a small preview field.
- The app module depends on a dedicated transliteration core and IME module, allowing the keyboard service to remain separate from setup UI.
- The project shares canonical mapping/dictionary/orthography data with the Python transliteration repository.
- The README records JVM conformance tests, Android lint and debug APK CI, but it is still an early preview.
- Keyboard behavior must account for sensitive fields, password input types, composing text, cursor movement and third-party editor compatibility.

## Performance rules

1. Keep the key event path allocation-light and avoid disk/network work while a key is pressed.
2. Load and validate mapping/dictionary data once per process with bounded memory.
3. Keep composing text and cursor updates correct for Devanagari combining marks and multi-code-point graphemes.
4. Avoid recomposing the whole keyboard view for every key event; isolate changing key/highlight/suggestion state.
5. Bound suggestion candidates and any learned-word cache.
6. Respect password and sensitive input types; disable or minimize suggestions and never retain typed content.
7. Keep haptic/audio feedback optional and avoid continuous animations.
8. Preserve offline operation, no INTERNET permission and the shared engine's regression vectors.

## Measurement

On low-, mid- and high-tier Android devices measure key-to-commit latency, first-key cold start, memory after keyboard open/close cycles, CPU during continuous typing, battery/thermal behavior and compatibility with common text fields. Test English, Roman Nepali, Devanagari composition, punctuation, emoji, cursor edits, password fields and landscape mode.

Record Android version, device, keyboard height, font scale and editor app. Use Android Studio Profiler and Macrobenchmark where available.

## Acceptance gates

- No lost/duplicated characters or cursor jumps.
- Devanagari composition and backspace behave correctly.
- Sensitive/password fields do not expose or retain typed text.
- No network permission or telemetry is introduced.
- Memory does not grow across repeated IME open/close sessions.
- Existing conformance vectors, JVM tests, Android lint and APK build pass.

## Safe sequence

Capture device baselines; profile key event and composing-text paths; optimize only measured work; add editor/IME regression tests; run JVM tests, lint and debug build; validate on real devices before release.

## Non-goals

No cross-platform framework rewrite, no cloud dictionary, no analytics, and no speculative AI suggestions that increase latency or expose typed content.