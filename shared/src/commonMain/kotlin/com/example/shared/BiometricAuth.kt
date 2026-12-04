package com.example.shared

/** Biometric result. Fail-closed: any error => not authenticated. */
sealed interface BiometricResult {
    data object Success : BiometricResult
    data object Failed : BiometricResult
    data object Cancelled : BiometricResult
    data object NotEnrolled : BiometricResult
    data object NotAvailable : BiometricResult
    data class Error(val message: String) : BiometricResult
}

/** True only when [BiometricResult.Success]. Fail-closed. */
fun BiometricResult.isAuthenticated(): Boolean = this is BiometricResult.Success

/**
 * Biometric auth. Android `actual` uses androidx.biometric (BiometricPrompt + Keystore-bound key);
 * iOS `actual` uses LocalAuthentication (Face ID / Touch ID / Optic ID) + Secure Enclave.
 * Preserve existing Android biometric module; do not weaken. iOS parity NOT TESTED.
 */
expect object BiometricAuth {
    /** Whether strong biometric hardware + enrollment is available. */
    fun isAvailable(): Boolean

    /** Whether device has a secure lock (fallback). */
    fun isDeviceSecure(): Boolean

    /** Prompt for biometric auth. */
    suspend fun authenticate(title: String, subtitle: String? = null, negativeButton: String = "Cancel"): BiometricResult
}
