# Polang Camera

Polang Camera is the standalone camera and on-device beauty application split from PoLang.

- Native Android host with CameraX, Compose and the existing beauty engine.
- Voice control is visible by default but starts disabled; tapping the voice button explicitly enables it.
- Native iOS host with AVFoundation, Metal and on-device face landmarks.
- No PoLang account, server, gallery organizer, chat runtime, signing material or user data.

Source snapshot: `70c24d14b65692b104fc669b3f299cc21e2927e4` from the private PoLang repository.

This repository intentionally starts with fresh Git history. The source snapshot identifier is provenance metadata, not a Git remote dependency.

## Build

Android:

```bash
./gradlew :androidApp:testDebugUnitTest :androidApp:assembleDebug
```

iOS:

```bash
cd iosApp
xcodegen generate
pod install
xcodebuild -workspace PoLangCamera.xcworkspace -scheme PoLangCamera \
  -destination 'generic/platform=iOS' CODE_SIGNING_ALLOWED=NO build
```

The iOS simulator cannot link the arm64-only MNN framework; use an iOS device for runtime verification.
