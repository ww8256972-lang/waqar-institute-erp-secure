package com.example.shared

import kotlin.test.Test
import kotlin.test.assertTrue

class PlatformTest {
    @Test fun platform_name_not_blank() { assertTrue(Platform.name.isNotBlank()) }

    @Test fun platform_exactly_one_os() {
        assertTrue(Platform.isAndroid != Platform.isIos) // exactly one
    }

    @Test fun native_report_fail_closed_default() {
        val insecure = NativeSecurityReport(
            rootedOrJailbroken = true, emulatorOrSimulator = false, debuggerAttached = false,
            hookingDetected = false, tampered = false, integrityOk = true, secureHardware = true,
        )
        assertTrue(!insecure.isSecure) // rooted => not secure
    }

    @Test fun biometric_fail_closed() {
        assertTrue(!BiometricResult.Failed.isAuthenticated())
        assertTrue(!BiometricResult.NotAvailable.isAuthenticated())
        assertTrue(BiometricResult.Success.isAuthenticated())
    }
}
