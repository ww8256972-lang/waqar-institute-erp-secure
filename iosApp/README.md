# iosApp — Compose Multiplatform iOS host

Complete Xcode project structure for KMP targets `iosArm64` + `iosSimulatorArm64`, consuming `Shared.framework`
produced by `:shared`. **NOT TESTED here** (no Xcode / Kotlin-Native iOS toolchain on this device); CI `macos-latest` is source of truth.

- `iosApp.xcodeproj/project.pbxproj` + shared scheme `iosApp`.
- Build phase `:shared:embedAndSignAppleFrameworkForXcode`.
- `Configuration.xcconfig`: bundle id `com.aistudio.waqarinstitute.wciapp`, `DEVELOPMENT_TEAM=$(APPLE_TEAM_ID)`,
  unsigned (`CODE_SIGNING_ALLOWED=NO`), `IPHONEOS_DEPLOYMENT_TARGET=16.0`. **No secrets committed.**
- `iosApp/Info.plist`, entitlements, asset catalog.
- Firebase iOS: copy real `GoogleService-Info.plist` to `iosApp/iosApp/GoogleService-Info.plist` (uncommitted);
  **not required to build**; `GoogleService-Info.plist.example` is a placeholder. Firebase-iOS `actual` NOT TESTED.
- SwiftUI host `iOSApp.swift` -> Compose `MainViewController` from `Shared`.

CI unsigned `.ipa`: see `.github/workflows/build.yml` (`ios` job, `xcodebuild ... CODE_SIGNING_ALLOWED=NO`, `Payload` zip).
