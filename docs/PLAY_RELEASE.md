# Google Play release guide

Step-by-step checklist for publishing Nepali Translit Keyboard on Google Play.
The debug build and automated CI checks pass. A signed release build and
physical-device QA are still pending; complete those before Play submission.
The remaining steps include manual Play Console actions that cannot be
automated from this repository.

## 1. One-time setup

1. Create a Google Play Console developer account (one-time US$25 fee) at
   https://play.google.com/console — account type: Personal or Organization.
2. Create an **upload key** (Play App Signing keeps the app signing key):
   ```sh
   keytool -genkeypair -v -keystore upload-key.jks -alias upload \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
   Store `upload-key.jks` and its passwords in offline secure storage.
   **Never commit the keystore.** Losing it means a new Play listing.
3. Add GitHub secrets (repo Settings → Secrets and variables → Actions):
   - `KEYSTORE_BASE64` — `base64 -w0 upload-key.jks`
   - `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`
4. Publish the privacy policy URL. The repo ships `docs/privacy-policy.html`;
   enable GitHub Pages (Settings → Pages → Deploy from branch → `main` → `/docs`)
   and use `https://khemraj73-coder.github.io/nepali-translit-keyboard/privacy-policy.html`.
   Until Pages is enabled, the GitHub file URL also works:
   `https://github.com/khemraj73-coder/nepali-translit-keyboard/blob/main/PRIVACY.md`.

## 2. Build the release

```sh
git tag v1.0.0
git push origin v1.0.0
```

The Release workflow runs tests, lint, the privacy gate, builds a **signed**
AAB + APK (R8-minified), verifies the signature, and publishes a GitHub
Release. `versionName` comes from the tag (`1.0.0`), `versionCode` from the
workflow run number (always increasing).

## 3. Play Console — create app

- App name: **Nepali Translit Keyboard** (package
  `io.github.khemraj73coder.translitkeyboard` — fixed at first upload).
- Default language: English (United States). Add Nepali listing from
  `fastlane/metadata/android/ne/`.
- App (personalization) / Category: **Personalization** (or Tools).
- Free app. No ads.

## 4. Store listing (copy from fastlane/metadata)

| Asset | Source |
|---|---|
| Short description | `en-US/short_description.txt` |
| Full description | `en-US/full_description.txt` |
| Icon (512×512) | `en-US/images/icon.png` |
| Feature graphic (1024×500) | `en-US/images/featureGraphic.png` |
| Phone screenshots (≥2) | `en-US/images/phoneScreenshots/` |
| Release notes | `en-US/changelogs/default.txt` |

Contact email: Khemraj73@gmail.com. Website: the GitHub repo URL.

## 5. Declarations (answer exactly like this)

- **Data safety:** No data collected, no data shared. No INTERNET permission,
  no analytics, no ads, no accounts. (The keyboard processes keystrokes
  locally only; nothing leaves the device.)
- **Privacy policy URL:** see step 1.4.
- **App access:** No login or restricted areas.
- **Target audience:** General audience (13+). Not designed for children.
- **News app:** No.
- **Content rating:** Complete the questionnaire (no violence, no user
  content, no purchases). Expected: Everyone.
- **Keyboard / IME disclosure:** In the Data safety → "Data collection and
  security" notes and in the store listing, state that an enabled keyboard
  can observe typed text, that this keyboard never stores or transmits it,
  and that password fields use plain English.

## 6. Upload and release

1. Production → Create release → upload `app-release.aab` from the GitHub
   Release (or run `fastlane internal` / `fastlane production` with a service
   account — see `fastlane/Fastfile`).
2. Name the release `1.0.0 (1)`, add release notes from the changelog file.
3. Review → Start rollout. Play review typically takes a few days for a new
   keyboard app; keep the GitHub Release assets as the fallback download.

## 7. After release

- Verify the Play listing, icon, screenshots and privacy URL render correctly.
- Record device QA evidence in `docs/QA_CHECKLIST.md`.
- For the next version: bump the tag (`v1.0.1`), push, repeat step 2.
  Never reuse a `versionCode`; the workflow run number guarantees increase.
