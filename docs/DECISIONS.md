# Decisions

- Application ID: io.github.khemraj73coder.translitkeyboard.
- Android 17 is the latest stable target API 37; targetSdk is 37. CI currently compiles against API 36 because sdkmanager did not publish the API 37 platform package in its available repository index.
- AGP 9.4.0, Gradle 9.6.0, Kotlin 2.2.10 and JDK 17 baseline.
- AGP built-in Kotlin is disabled to keep the explicit Kotlin Android plugin and KSP/JVM plugin setup consistent.
- kotlinx.serialization JSON parses canonical shared resources.
- No network permission, analytics or telemetry.
- English-only fallback for password/incognito editors; prefix typing is a later extension.
