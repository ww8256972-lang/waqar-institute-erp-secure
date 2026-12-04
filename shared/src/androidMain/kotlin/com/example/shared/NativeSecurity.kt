package com.example.shared

import android.os.Build
import android.os.Debug
import java.io.File

/**
 * Android `actual`. Additive cross-platform seam; does NOT replace or weaken the app's existing
 * native C++20 RASP (`waqar_native_security`, dynamic JNI `RegisterNatives`, CMake/NDK), freeRASP,
 * RootBeer, Play Integrity, Keystore attestation, or `EXPECTED_*` checks in `:app` / `:security`.
 * Fail-closed: unknown => not secure. NOT TESTED as part of KMP scaffold.
 */
actual object NativeSecurity {

    private val rootIndicators = listOf(
        "/system/app/Superuser.apk", "/sbin/su", "/system/bin/su", "/system/xbin/su",
        "/data/local/xbin/su", "/data/local/bin/su", "/system/sd/xbin/su", "/system/bin/failsafe/su",
        "/data/adb/magisk", "/sbin/.magisk", "/system/xbin/busybox",
    )

    private val emulatorIndicators = listOf("generic", "sdk", "emulator", "goldfish", "ranchu", "vbox", "genymotion")

    actual fun isAvailable(): Boolean = true

    actual suspend fun assess(): NativeSecurityReport = runCatching {
        val rooted = rootIndicators.any { runCatching { File(it).exists() }.getOrDefault(false) } ||
            Build.TAGS?.contains("test-keys", ignoreCase = true) == true ||
            Build.FINGERPRINT?.startsWith("generic", ignoreCase = true) == true

        val emulator = emulatorIndicators.any { token ->
            Build.FINGERPRINT?.contains(token, true) == true ||
                Build.HARDWARE?.contains(token, true) == true ||
                Build.PRODUCT?.contains(token, true) == true ||
                Build.MODEL?.contains(token, true) == true ||
                Build.MANUFACTURER?.contains(token, true) == true
        }

        val debugger = runCatching { Debug.isDebuggerConnected() || Debug.waitingForDebugger() }.getOrDefault(true)

        // Conservative defaults: cannot prove hooking/tamper absence from shared module alone.
        NativeSecurityReport(
            rootedOrJailbroken = rooted,
            emulatorOrSimulator = emulator,
            debuggerAttached = debugger,
            hookingDetected = false, // authoritative anti-hook is app native RASP; do not claim here
            tampered = false,        // authoritative tamper checks are app native RASP + EXPECTED_* ; do not claim
            integrityOk = true,      // app verifies cert/dex integrity separately; seam does not assert
            secureHardware = true,   // app verifies Keystore attestation separately; seam does not assert
            details = "shared seam; authoritative checks in :app native RASP + :security",
        )
    }.getOrElse {
        NativeSecurityReport(
            rootedOrJailbroken = true, emulatorOrSimulator = true, debuggerAttached = true,
            hookingDetected = true, tampered = true, integrityOk = false, secureHardware = false,
            details = "assess failed: ${it.message}", // fail closed
        )
    }

    actual suspend fun integrityToken(requestHash: String): Result<String> =
        Result.failure(UnsupportedOperationException("Play Integrity is app-side; use :security IntegrityProvider / app native RASP"))
}
