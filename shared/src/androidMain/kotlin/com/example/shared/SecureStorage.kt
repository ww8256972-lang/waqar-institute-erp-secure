package com.example.shared

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/** Android `actual`. Android Keystore + EncryptedSharedPreferences (preserve existing). Secrets never logged. */
actual class SecureStorage actual constructor(private val name: String) {

    private val prefs: SharedPreferences by lazy {
        val ctx = AndroidContext.appContext ?: error("AndroidContext.appContext not set")
        val masterKey = MasterKey.Builder(ctx).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        EncryptedSharedPreferences.create(
            ctx, name, masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    actual fun getString(key: String): String? = prefs.getString(key, null)

    actual fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    actual fun getBytes(key: String): ByteArray? {
        val s = prefs.getString(key, null) ?: return null
        return android.util.Base64.decode(s, android.util.Base64.NO_WRAP)
    }

    actual fun putBytes(key: String, value: ByteArray) {
        prefs.edit().putString(key, android.util.Base64.encodeToString(value, android.util.Base64.NO_WRAP)).apply()
    }

    actual fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    actual fun clear() {
        prefs.edit().clear().apply()
    }

    actual fun wipe(buffer: ByteArray) {
        java.util.Arrays.fill(buffer, 0.toByte())
    }

    actual companion object {
        actual fun open(name: String): SecureStorage = SecureStorage(name)
    }
}
