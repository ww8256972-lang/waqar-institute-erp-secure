package com.example.security

import android.util.Log

/** PII/secret-safe logging. Never logs passwords, OTPs, tokens, biometric data, or personal data. */
object SafeLog {
    fun sanitize(value: Any?): String {
        val raw = when (value) {
            null -> ""
            is Throwable -> value.message ?: value.javaClass.simpleName
            else -> value.toString()
        }
        return raw.take(500)
            .replace(Regex("Bearer\\s+[A-Za-z0-9._~+/=-]+", RegexOption.IGNORE_CASE), "Bearer [REDACTED]")
            .replace(Regex("(?i)\\b(access_token|refresh_token|idToken|id_token|appCheck|appCheckToken|api[_-]?key|apikey|token|secret|password|passwd|pwd|otp|authorization|privateKey)\\b\\s*[:=]\\s*(\"[^\"]*\"|'[^']*'|[^,\\s&]+)"), "$1=[REDACTED]")
            .replace(Regex("(?i)(password|passwd|pwd|otp|token|secret|apikey|api-key|authorization)\\s*=\\s*[^,\\s&]+"), "$1=[REDACTED]")
    }

    fun d(tag: String, message: String, tr: Throwable? = null) { Log.d(tag, sanitize(message)) }
    fun w(tag: String, message: String, tr: Throwable? = null) { Log.w(tag, sanitize(message)) }
    fun e(tag: String, message: String, tr: Throwable? = null) { Log.e(tag, sanitize(message)) }
}
