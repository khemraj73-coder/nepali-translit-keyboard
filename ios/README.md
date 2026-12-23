# Nepali Transliteration for iOS

Native iOS host app and Custom Keyboard Extension. Transliteration is offline and uses the same JSON mapping, dictionary, orthography corrections, and shared test vectors as the Android/Kotlin implementation.

## Build

Install Xcode and [XcodeGen](https://github.com/yonaskolb/XcodeGen), then:

```sh
cd ios
xcodegen generate
xcodebuild -project NepaliTranslit.xcodeproj -scheme NepaliTranslit -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO build
xcodebuild -project NepaliTranslit.xcodeproj -scheme NepaliTranslit -destination 'platform=iOS Simulator,name=iPhone 16' CODE_SIGNING_ALLOWED=NO test
```

## Enable on iPhone/iPad

Install a correctly signed app build, then open Settings → General → Keyboard → Keyboards → Add New Keyboard and select Nepali Transliteration. The extension intentionally sets `RequestsOpenAccess=false`: it does not request Full Access, has no network entitlement, and performs conversion locally.

## Release status

GitHub Actions can build and test the simulator target and create an unsigned device archive. An unsigned archive is **not** an installable IPA. A device-installable IPA and App Store/TestFlight distribution require an Apple Developer account, a valid signing certificate, and provisioning profiles. No signing secrets are expected or committed.

## Notes

The keyboard is a first implementation. iOS host apps may restrict custom keyboards in secure text fields and some input contexts. Keyboard switching is provided through the globe key. The language toggle and symbol key are placeholders pending UX refinement.
