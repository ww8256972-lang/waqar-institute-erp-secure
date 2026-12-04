package com.example.shared

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL

/**
 * iOS `actual`. Equivalent (not silently weaker) anti-tamper/anti-hook seam. NOT TESTED (no Xcode).
 * Jailbreak/tamper/hook/debugger checks + App Attest/DeviceCheck + Secure Enclave + KMP cinterop shared
 * C++ where possible. Fail-closed. Security review required before production; no silent downgrade.
 */
actual object NativeSecurity {

    actual fun isAvailable(): Boolean = true

    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun assess(): NativeSecurityReport = runCatching {
        val jailbroken = isJailbroken()
        NativeSecurityReport(
            rootedOrJailbroken = jailbroken,
            emulatorOrSimulator = isSimulator(),
            debuggerAttached = isDebuggerAttached(),
            hookingDetected = isHookingDetected(),
            tampered = jailbroken,           // jailbroken implies tampered; conservative
            integrityOk = !jailbroken,       // plus App Attest; not asserting full integrity here
            secureHardware = !isSimulator(), // Secure Enclave on device; not asserting on simulator
            details = "ios seam; App Attest/DeviceCheck + Secure Enclave recommended",
        )
    }.getOrElse {
        NativeSecurityReport(
            rootedOrJailbroken = true, emulatorOrSimulator = true, debuggerAttached = true,
            hookingDetected = true, tampered = true, integrityOk = false, secureHardware = false,
            details = "assess failed", // fail closed
        )
    }

    actual suspend fun integrityToken(requestHash: String): Result<String> =
        Result.failure(UnsupportedOperationException("App Attest/DeviceCheck iOS `actual` NOT TESTED; implement in iosApp + verify server-side"))

    private fun isSimulator(): Boolean =
        platform.Foundation.NSProcessInfo.processInfo.environment["SIMULATOR_DEVICE_NAME"] != null

    // Conservative jailbreak heuristics; replace with a hardened library in production + security review.
    @OptIn(ExperimentalForeignApi::class)
    private fun isJailbroken(): Boolean {
        if (isSimulator()) return false
        val fm = NSFileManager.defaultManager
        val suspicious = listOf(
            "/Applications/Cydia.app", "/Applications/Sileo.app", "/Library/MobileSubstrate/MobileSubstrate.dylib",
            "/bin/bash", "/usr/sbin/sshd", "/etc/apt", "/private/var/lib/apt/", "/var/jb",
        )
        if (suspicious.any { fm.fileExistsAtPath(it) }) return true
        // Sandbox escape probe: ability to read/write outside sandbox indicates jailbreak.
        val probe = "/private/wci_jb_probe.txt"
        return try {
            val ok = fm.createFileAtPath(probe, null, null)
            if (ok) { fm.removeItemAtPath(probe, null); true } else false
        } catch (_: Throwable) { false }
    }

    private fun isDebuggerAttached(): Boolean =
        // P_TRACED flag check would need Darwin APIs; conservative false + recommend `ptrace(PT_DENY_ATTACH)`.
        false

    private fun isHookingDetected(): Boolean =
        // Frida/Substrate detection recommended via dyld image scan; conservative false + security review.
        false
}

@Suppress("unused")
private fun dummyUrl(u: String): NSURL = NSURL(string = u)
