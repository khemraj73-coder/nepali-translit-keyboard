# Project guide

Modules: translit-core (pure Kotlin/JVM), ime (InputMethodService + Canvas), app (setup/settings).

Branding is defined in meta.json. Never change it without being asked.

Privacy is mandatory: no INTERNET permission, analytics, telemetry, remote API, crash reporting or keystroke logging. Disable backup. Never learn from password/incognito editors.

The canonical transliteration data is in nepali-translit/data. Keep all JSON resources and conformance vectors in sync. Run `gradle :translit-core:test :app:lint :app:assembleDebug`. Read docs/PROGRESS.md and continue from the first incomplete phase. Never claim device QA without recorded evidence.
