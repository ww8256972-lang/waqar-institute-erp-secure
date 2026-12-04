# Kotlin Multiplatform + Compose Multiplatform Conversion Implementation Plan

> **Execution:** Follow this plan task-by-task within the user-authorized scope. User-approved on 2026-12-04:
> Approach **A** (new `shared` KMP module + keep `app` + add `iosApp`), **separate git worktree + branch**
> (`kmp-conversion`), **checkpoint commits**, **verify in CI**, **unsigned iOS `.ipa`** + secrets placeholders,
> **`GoogleService-Info.plist` expected later** (not required to build).

**Goal:** Convert the native Android Kotlin + Jetpack Compose app **"Waqar Institute"** into a complete Kotlin
Multiplatform + Compose Multiplatform project targeting **Android + iOS (`iosArm64`, `iosSimulatorArm64`)**,
with `commonMain`/`androidMain`/`iosMain`, `expect`/`actual` bridges (Firebase, encrypted storage, biometrics,
QR scanning, native security), a complete `iosApp` Xcode structure, and CI `.github/workflows/build.yml`
(signed Android APK on `ubuntu-latest` + unsigned iOS `.ipa` on `macos-latest`) — **without removing, mocking,
or breaking any existing feature, UI/UX, or security module.**

**Architecture:** New `:shared` KMP library. Pure-Kotlin/platform-free code → `commonMain`; Android-only →
`androidMain`; iOS → `iosMain`. `app` (Android application) depends on `shared`. `:security` and `shared-crypto`
are preserved; platform-free parts are hoisted, Android-only parts stay Android-side. `expect`/`actual` seams
(`Platform`, `FirebaseBridge`, `SecureStorage`, `BiometricAuth`, `QrScanner`, `NativeSecurity`) hide platform
APIs. Native C++20 RASP stays Android-only (`androidMain`) behind `NativeSecurity`; iOS `actual` provides an
equivalent (not silently weaker) path. Compose UI shared via Compose Multiplatform.

**Tech Stack:** Kotlin 2.2.10, Kotlin Multiplatform `org.jetbrains.kotlin.multiplatform`, Compose Multiplatform
`org.jetbrains.compose`, AGP 9.1.1, Gradle 9.3.1, `kotlinx-coroutines` 1.10.2, `kotlinx-serialization`,
Firebase (Android BOM 34.17.0 + iOS Firebase SDK, KMP `expect`/`actual`), BouncyCastle (Android) + iOS
equivalent for PQC, SQLCipher + iOS encrypted store, Tink + iOS crypto, Biometric/Face ID-Touch ID, ML Kit /
AVFoundation+Vision QR, native C++20 RASP (Android) + iOS `actual`, Xcode `iosApp`, GitHub Actions.

## Honesty / verification policy (mandatory)

- This environment has **no Android SDK/NDK, no Xcode, no Kotlin/Native iOS toolchain**; cannot compile either
  target locally. **Source-of-truth = CI on `ubuntu-latest` + `macos-latest`.**
- Nothing here claims a successful build/test. Items are **PASS / FAIL / NOT TESTED** with evidence per
  `AGENTS.md`. Android regressions are guarded by re-running existing `:app` + `:security` tests in CI.
- **No silent security downgrade.** iOS `actual`s preserve contracts + fail-closed behavior; iOS security
  parity (PQC `HybridKem`, native RASP, Play Integrity→App Attest, Keystore→Keychain/Secure Enclave,
  SQLCipher→iOS encrypted DB, Tink→iOS) is structural and **NOT TESTED**; requires `macos-latest`, a device,
  secrets, and a **security review**. Android-only pieces with no honest iOS equivalent are isolated behind
  `expect`, never faked/mocked in security paths.

## Security impact review (Android-PT, applied; no active testing authorized)

- Keep all security modules: `:security`, `shared-crypto` `HybridKem`, SQLCipher, `androidx.security.crypto`,
  Tink, freeRASP (Talsec), RootBeer, appmattus CT, Play Integrity, native C++20 RASP, lsparanoid, Ed25519
  update verification, network security config, `EXPECTED_RELEASE_CERT_SHA256`, `EXPECTED_DEX_CRC32`.
- `HybridKem` uses **BouncyCastle + JCA** → **not Kotlin/Native-compatible**; cannot claim iOS parity.
  Keep Android-only; add iOS `actual` seam; flag as a security gap. Do not weaken AES-GCM/HKDF/ML-KEM params.
- Native C++20 RASP (`app/src/main/cpp`, CMake/NDK) stays Android `androidMain`; not removed.
- No secrets added; no mocking in security paths; fail-closed defaults preserved.
- No dynamic testing / Frida / bypass performed (not requested; no authorization; nothing to bypass).

## Multi-agent safety (AGENTS.md)

- Work in isolated worktree branch `kmp-conversion`. Never `git reset --hard` / `git checkout --` / `git clean`.
- Never overwrite pre-existing uncommitted changes (`.github/workflows/deploy-openai-proxy.yml`,
  `app/.../FirebaseAuthServiceProvider.kt`, `app/src/main/res/xml/network_security_config.xml`,
  `app/src/test/.../AdminPersistenceAndAuthFlowTest.kt`, `firestore.rules`, untracked
  `.github/workflows/full-app-e2e-test.yml`). Those are not present in this worktree (branched from `main`).
- **Zero deletion:** `git mv` (reversible) only; nothing removed. Read file on disk before editing.
- Never run two Gradle builds at once on this 3.5 GB phone (not building locally anyway). Checkpoint-commit.
- Verify `.gitignore` excludes build outputs; check no secrets staged. Add new `.github/workflows/build.yml`
  **without** modifying existing workflows.

## Assumptions

1. iOS bundle id = `com.aistudio.waqarinstitute.wciapp`; `DEVELOPMENT_TEAM`=secret `APPLE_TEAM_ID`; unsigned output.
2. `GoogleService-Info.plist` provided later at `iosApp/iosApp/GoogleService-Info.plist`; build must not require it.
3. iOS Firebase config not invented; Android `google-services.json` unchanged (`googleServices` passthrough WARN).
4. KMP/Compose-Multiplatform versions pinned best-known; **must be confirmed green in CI**; NOT TESTED here.
5. `:security` (`com.institute.security`) + `shared-crypto` keep API; rewired, not rewritten.

## Decision log

- **A over B/C.** Keep `app`, add `shared`, add `iosApp`. Least invasive; nothing breaks; honest verification.
- **Cannot relocate all 210 `.kt` in one unverifiable pass.** Scaffold KMP + seams + CI now; stage per-file
  relocation into `commonMain` as a verified CI phase (`git mv`, nothing removed). Do not claim completion.
- **`HybridKem` not force-moved to commonMain** (BC/JCA). Preserve Android; iOS seam NOT TESTED.
- **Native C++20 RASP Android-only**; iOS `actual` equivalent NOT TESTED; no silent weakening.
- **Unsigned iOS `.ipa`** (user) + secrets placeholders; no committed credentials; `CODE_SIGNING_ALLOWED=NO`
  for the unsigned artifact, team supplied at runtime.
- **New workflow `build.yml`**, existing workflows untouched.

---

## Tasks

### Task 1: Version catalog + plugins
**Files:** Modify `gradle/libs.versions.toml`, `build.gradle.kts`, `settings.gradle.kts`
Add `kotlin-multiplatform` + `org.jetbrains.compose` plugins (apply false), `composeMultiplatform` version;
`include(":shared")`. Keep all existing entries.

### Task 2: `:shared` KMP module
**Files:** Create `shared/build.gradle.kts`, `shared/src/commonMain/kotlin/...`,
`shared/src/androidMain/kotlin/...`, `shared/src/iosMain/kotlin/...`, `shared/src/commonTest/...`.
`org.jetbrains.kotlin.multiplatform` + `com.android.library` + `org.jetbrains.compose` + kotlinx-serialization;
`androidTarget` + `iosArm64` + `iosSimulatorArm64`; `XCFramework`/`framework { baseName="Shared" }`;
`binaries.framework`. Android-only deps in `androidMain`; common in `commonMain`.

### Task 3: `expect`/`actual` seams
common `expect`, android `actual`, ios `actual`:
`Platform`, `FirebaseBridge`, `SecureStorage`, `BiometricAuth`, `QrScanner`, `NativeSecurity`. No mocks; fail closed.

### Task 4: Wire `app` -> `shared`
**Files:** Modify `app/build.gradle.kts` `implementation(project(":shared"))`. Do not remove `:security`,
`shared-crypto` source-dir wiring, native CMake, signing, security plugins. (No app source moved in this pass.)

### Task 5: `iosApp` complete Xcode structure
`iosApp/iosApp.xcodeproj/project.pbxproj`, `iosApp/iosApp/Info.plist`, `iOSApp.swift`, `ContentView.swift`,
`Assets.xcassets`, `Configuration.xcconfig`, `iosApp/GoogleService-Info.plist` (placeholder, not required),
`iosApp/iosApp.entitlements`, build phase `embedAndSignAppleFrameworkForXcode`, scheme `iosApp`, README.
NOT TESTED (no Xcode).

### Task 6: CI `.github/workflows/build.yml`
New file only. Job `android` (`ubuntu-latest`, JDK21, Android SDK + NDK 27.0.12077973 + CMake 3.22.1,
reuse `RELEASE_KEYSTORE_BASE64`/`STORE_PASSWORD`/`KEY_PASSWORD`/`KEYSTORE_PATH`, signed APK artifact,
`:app:assembleRelease`, `:app:testDebugUnitTest`, `:security:testDebugUnitTest`, `-PenableNativeCxxBuild=true`).
Job `ios` (`macos-latest`, Xcode, `xcodebuild ... CODE_SIGNING_ALLOWED=NO`, unsigned `.ipa` via `Payload` zip,
`APPLE_TEAM_ID` placeholder secret, optional `GoogleService-Info.plist`, artifact). `build.yml` separate from
existing workflows. No secrets committed.

### Task 7: `.gitignore`
Add KMP `shared/build`, `iosApp/build`, `*.xcframework`, `DerivedData`, `Pods`, `*.xcuserstate`, `Payload`,
`*.ipa` (keep source), Xcode user data. Keep Android entries. No secret files.

### Task 8: Staged verified relocation (NOT done here; NOT TESTED)
Plan `git mv` pure-Kotlin files → `shared/commonMain`, Android → `shared/androidMain`, behind CI green.
Documented; **not executed** in this unverifiable environment. Nothing removed.

### Task 9: Checkpoint
`git status --porcelain`, confirm no secrets, commit.
