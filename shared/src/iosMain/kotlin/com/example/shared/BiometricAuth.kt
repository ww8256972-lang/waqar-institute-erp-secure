package com.example.shared

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthentication
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import kotlin.coroutines.resume

/**
 * iOS `actual`. LocalAuthentication Face ID / Touch ID / Optic ID (+ device passcode fallback).
 * Fail-closed. NOT TESTED (no Xcode). No silent downgrade; production needs NSFaceIDUsageDescription.
 */
@OptIn(ExperimentalForeignApi::class)
actual object BiometricAuth {

    actual fun isAvailable(): Boolean = runCatching {
        val ctx = LAContext()
        ctx.canEvaluatePolicy(LAPolicyDeviceOwnerAuthenticationWithBiometrics, null)
    }.getOrDefault(false)

    actual fun isDeviceSecure(): Boolean = runCatching {
        LAContext().canEvaluatePolicy(LAPolicyDeviceOwnerAuthentication, null)
    }.getOrDefault(false)

    actual suspend fun authenticate(title: String, subtitle: String?, negativeButton: String): BiometricResult =
        suspendCancellableCoroutine { cont ->
            val ctx = LAContext()
            val policy = LAPolicyDeviceOwnerAuthenticationWithBiometrics
            if (!ctx.canEvaluatePolicy(policy, null)) {
                cont.resume(BiometricResult.NotAvailable)
                return@suspendCancellableCoroutine
            }
            val reason = listOfNotNull(title, subtitle).joinToString("\n")
            ctx.evaluatePolicy(policy, localizedReason = reason) { success, error ->
                val result = when {
                    success -> BiometricResult.Success
                    error == null -> BiometricResult.Failed
                    error.code == -2L -> BiometricResult.Cancelled      // LAErrorUserCancel
                    error.code == -4L -> BiometricResult.Cancelled      // LAErrorSystemCancel
                    error.code == -5L -> BiometricResult.Cancelled      // LAErrorAppCancel
                    error.code == -6L -> BiometricResult.NotEnrolled    // LAErrorBiometryNotEnrolled (approx)
                    error.code == -7L -> BiometricResult.NotAvailable   // LAErrorBiometryNotAvailable
                    error.code == -8L -> BiometricResult.Failed         // LAErrorBiometryLockout
                    else -> BiometricResult.Error(error.localizedDescription)
                }
                if (cont.isActive) cont.resume(result)
            }
        }
}
