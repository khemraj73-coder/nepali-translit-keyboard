# Architecture

translit-core is pure Kotlin/JVM and loads shared JSON classpath resources.
It also hosts the pure `ComposingBuffer` composing state (JVM-tested).
ime contains the InputMethodService (View-hierarchy keyboard: candidate
strip + QWERTY/shift/symbols layers) and the password/numeric input policy.
app contains the Compose setup/settings activity. Shared JSON is copied from
nepali-translit. Settings flow through one SharedPreferences file
(`translit_settings`, keys in `KeyboardSettings`) read by both app and IME.
No module requests INTERNET; backup and data extraction exclude settings.
