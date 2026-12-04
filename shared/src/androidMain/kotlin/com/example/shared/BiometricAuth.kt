package com.example.shared

import android.content.Context
import androidx.biometric.BiometricManager

/**
 * Android `actual`. androidx.biometric. Additive seam; app's existing biometric module preserved.
 * NOTE: full BiometricPrompt requires a FragmentActivity host; `authenticate` is NOT TESTED in shared and
 * returns [BiometricResult.NotAvailable] unless the app routes a host. Use app biometric for production.
 * Fail-closed.
 */
actual object BiometricAuth {

    actual fun isAvailable(): Boolean = runCatching {
        val ctx = AndroidContext.appContext ?: return false
        BiometricManager.from(ctx).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }.getOrDefault(false)

    actual fun isDeviceSecure(): Boolean = runCatching {
        val ctx = AndroidContext.appContext ?: return false
        val km = ctx.getSystemService(Context.KEYGUARD_SERVICE) as android.app.KeyguardManager
        km.isDeviceSecure
    }.getOrDefault(false)

    actual suspend fun authenticate(title: String, subtitle: String?, negativeButton: String): BiometricResult =
        // NOT TESTED: requires FragmentActivity + app routing; do not fake success.
        if (isAvailable()) BiometricResult.NotAvailable else BiometricResult.NotAvailable
}
