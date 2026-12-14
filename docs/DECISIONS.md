# Decisions

- Application ID: io.github.khemraj73coder.translitkeyboard.
- Android 17 is the latest stable target API 37; targetSdk is 37. CI compiles against API 36 because sdkmanager did not publish API 37 in its available package index.
- AGP 9.4.0, Gradle 9.6.0, built-in Kotlin/KGP 2.2.10, Compose compiler plugin 2.2.10 and JDK 17.
- Android modules use AGP 9 built-in Kotlin; the separate pure JVM module uses Kotlin JVM.
- kotlinx.serialization parses canonical shared JSON resources.
- No network permission, analytics or telemetry.
- Prefix typing, candidate UI and learning are later extensions.
