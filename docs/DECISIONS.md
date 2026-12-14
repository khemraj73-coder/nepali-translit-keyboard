# Decisions
- Application ID: io.github.khemraj73coder.translitkeyboard; reverse-domain based on GitHub identity, ownership/trademark not guaranteed.
- compile/target SDK 37; AGP 9.4.0; Gradle 9.6.0; Kotlin 2.2.10; JDK 17 baseline.
- kotlinx.serialization JSON is used for shared data.
- English-only fallback for password/incognito editors; no network permission or telemetry.
- Prefix typing is an extension and must not alter committed word behavior.
