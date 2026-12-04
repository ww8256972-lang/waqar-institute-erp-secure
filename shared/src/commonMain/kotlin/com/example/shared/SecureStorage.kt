package com.example.shared

/**
 * Encrypted key/value storage. Android `actual` uses Android Keystore + androidx.security.crypto
 * EncryptedSharedPreferences (preserve existing); iOS `actual` uses Keychain (kSecClassGenericPassword,
 * kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly). Secrets never in commonMain. iOS parity NOT TESTED.
 */
expect class SecureStorage {
    constructor(name: String)

    /** Read a UTF-8 string secret; null if absent. */
    fun getString(key: String): String?

    /** Write a UTF-8 string secret. */
    fun putString(key: String, value: String)

    /** Read raw bytes; null if absent. */
    fun getBytes(key: String): ByteArray?

    /** Write raw bytes. */
    fun putBytes(key: String, value: ByteArray)

    /** Remove a key. */
    fun remove(key: String)

    /** Clear all keys in this namespace. */
    fun clear()

    /** Best-effort wipe of an in-memory buffer. */
    fun wipe(buffer: ByteArray)

    companion object {
        /** Build a namespaced store. */
        fun open(name: String): SecureStorage
    }
}
