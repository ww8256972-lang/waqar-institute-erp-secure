import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Kotlin Multiplatform + Compose Multiplatform shared module.
// Source sets: commonMain / androidMain / iosMain (+ commonTest / androidUnitTest / iosTest).
// NOTE: cannot be compiled on this device (no Android SDK/NDK, no Xcode/Kotlin-Native iOS toolchain).
// Source-of-truth is CI on ubuntu-latest + macos-latest. See docs/plans/2026-12-04-kmp-conversion.md.
plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.org.jetbrains.compose)
  alias(libs.plugins.kotlin.compose) // Compose compiler plugin (org.jetbrains.kotlin.plugin.compose)
  alias(libs.plugins.kotlin.serialization)
  id("com.android.kotlin.multiplatform.library")
}

kotlin {
  // ---- Android target (consumed by :app; preserves existing Android behavior) ----
  androidTarget {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
  }

  // ---- iOS targets ----
  iosArm64()
  iosSimulatorArm64()

  // Framework produced for Xcode `iosApp`. Name "Shared".
  listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
    target.binaries.framework {
      baseName = "Shared"
      isStatic = true
      // binary option for safe memory model handled by Kotlin 2.2 defaults
    }
    // Kotlin/Native cinterop -> native Firebase iOS SDK (NOT web/JS). NOT TESTED; verify on macos-latest.
    // Framework search paths are provided by Xcode SPM + `FRAMEWORK_SEARCH_PATHS` / kotlin cinterop compilerOpts.
    target.compilations.getByName("main").cinterops {
      create("FirebaseCore") { defFile = project.file("src/nativeInterop/cinterop/FirebaseCore.def") }
      create("FirebaseAuth") { defFile = project.file("src/nativeInterop/cinterop/FirebaseAuth.def") }
      create("FirebaseFirestore") { defFile = project.file("src/nativeInterop/cinterop/FirebaseFirestore.def") }
    }
  }

  sourceSets {
    commonMain.dependencies {
      // Compose Multiplatform (replaces AndroidX Compose BOM on common; AndroidX still applied in :app)
      implementation(compose.runtime)
      implementation(compose.foundation)
      implementation(compose.material3)
      implementation(compose.ui)
      implementation(compose.components.resources)

      implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
      implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    }

    commonTest.dependencies {
      implementation(kotlin("test"))
      implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    }

    androidMain.dependencies {
      implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
      implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")
      // Firebase-Android for the Android `FirebaseBridge` `actual`. App initializes Firebase; no secrets here.
      implementation("com.google.firebase:firebase-auth")
      implementation("com.google.firebase:firebase-firestore")
      implementation("com.google.firebase:firebase-appcheck")
      implementation("com.google.firebase:firebase-appcheck-playintegrity")
      implementation("androidx.security:security-crypto:1.1.0-alpha06")
      implementation("androidx.biometric:biometric:1.1.0")
      implementation("androidx.camera:camera-core:1.5.0")
      implementation("androidx.camera:camera-camera2:1.5.0")
      implementation("androidx.camera:camera-lifecycle:1.5.0")
      implementation("androidx.camera:camera-view:1.5.0")
      implementation("com.google.mlkit:barcode-scanning:17.3.0")
      implementation("androidx.core:core-ktx:1.18.0")
      implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
      // Android-only security/feature deps stay Android-side; nothing removed from :app.
      // (freeRASP, RootBeer, Play Integrity, Tink-Android, SQLCipher, androidx.security.crypto,
      //  CameraX, ML Kit, Biometric, OkHttp-Android remain in :app / androidMain.)
    }

    // iosMain deps are linked via Kotlin/Native cinterop + CocoaPods/SPM at app level; none committed here.
    // Firebase iOS SDK is added in iosApp; plist not required to compile this module.
  }
}

extensions.configure<com.android.build.api.dsl.LibraryExtension>("android") {
  namespace = "com.example.shared"
  compileSdk = 36
  defaultConfig { minSdk = 24 }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
}

dependencies {
  add("androidMainImplementation", platform("com.google.firebase:firebase-bom:34.17.0"))
}
