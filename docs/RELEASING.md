# Releasing

Only tag after JVM tests, Android lint, the manifest privacy gate and the
device QA checklist (`docs/QA_CHECKLIST.md`) pass. Keep signing keys in
GitHub secrets or offline secure storage; never commit keys.

## Signing

Generate an upload key once (Play App Signing manages the app signing key):

```sh
keytool -genkeypair -v -keystore upload-key.jks -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000
```

Add these repository secrets (Settings → Secrets and variables → Actions):

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | `base64 -w0 upload-key.jks` |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | `upload` |
| `KEY_PASSWORD` | key password |

The release build reads them from the environment (`KEYSTORE_FILE` is set by
the workflow to the decoded keystore). Without them the release build fails
fast instead of silently producing an unsigned artifact.

## Versioning

- `versionName` comes from the git tag (`v1.0.0` → `1.0.0`).
- `versionCode` comes from the workflow run number (monotonically increasing,
  as Play requires). Local builds default to `1` / `1.0.0`.
- Never reuse a `versionCode` for a Play upload.

## Release flow

```sh
git tag v1.0.0
git push origin v1.0.0
```

The Release workflow: privacy gate → restore key → `:translit-core:test
:ime:test :app:lint :app:bundleRelease :app:assembleRelease` (R8-minified,
resource-shrunk) → `apksigner verify` + `jarsigner -verify` → GitHub Release
with `app-release.aab` (for Play) and `app-release.apk` (direct install).

## Play Store

Follow `docs/PLAY_RELEASE.md` for the full Play Console checklist, including
data-safety answers and the keyboard disclosure.

## F-Droid

Metadata lives at `metadata/io.github.khemraj73coder.translitkeyboard.yml`.
F-Droid builds need a Gradle wrapper (`gradle wrapper --gradle-version 9.6.0`)
committed first; CI currently uses `gradle/actions/setup-gradle` and needs no
wrapper. Generate the wrapper before submitting to F-Droid.

## Local build

Install JDK 17+, Gradle 9.6.0 and Android SDK Platform 36. Run:

```sh
gradle :translit-core:test :ime:test :app:lint :app:assembleDebug :app:bundleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Then open the app, enable the keyboard in Android Input Method settings,
select it, and try the test field.
