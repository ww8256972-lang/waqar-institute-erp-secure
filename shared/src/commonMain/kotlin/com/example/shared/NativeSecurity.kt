package com.example.shared

/** Native/anti-tamper security report. Fail-closed: treat any unknown as not-secure. */
data class NativeSecurityReport(
    val rootedOrJailbroken: Boolean,
    val emulatorOrSimulator: Boolean,
    val debuggerAttached: Boolean,
    val hookingDetected: Boolean,
    val tampered: Boolean,
    val integrityOk: Boolean,
    val secureHardware: Boolean,
    val details: String = "",
) {
    /** Fail-closed: secure only if integrity OK and no adverse signals. */
    val isSecure: Boolean
        get() = integrityOk && !tampered && !rootedOrJailbroken && !debuggerAttached && !hookingDetected
}

/**
 * Native security bridge. Android `actual` wraps the existing native C++20 RASP module
 * (`app/src/main/cpp`, CMake/NDK, JNI `native-security`) + freeRASP + RootBeer + Play Integrity +
 * Keystore attestation + `EXPECTED_RELEASE_CERT_SHA256` + `EXPECTED_DEX_CRC32` (preserved, not weakened).
 * iOS `actual` provides an equivalent (jailbreak/tamper/hook/debugger checks, App Attest/DeviceCheck,
 * Secure Enclave, KMP cinterop shared C++ where possible). NOT TESTED. No silent downgrade; fail closed.
 *
 * NOTE: Android-only `:app` native security remains the authoritative path; this `expect` is an additive
 * cross-platform seam. The Android `actual` does not remove or replace the app's existing RASP wiring.
 */
expect object NativeSecurity {
    /** Whether the native security library loaded. */
    fun isAvailable(): Boolean

    /** Collect a native security report. Fail-closed on any error. */
    suspend fun assess(): NativeSecurityReport

    /** Play Integrity (Android) / App Attest (iOS) token; empty if unavailable. Not a security bypass. */
    suspend fun integrityToken(requestHash: String): Result<String>
}

/** Convenience: fail-closed check. */
suspend fun isDeviceSecureFailClosed(): Boolean = runCatching { NativeSecurity.assess().isSecure }.getOrDefault(false)
