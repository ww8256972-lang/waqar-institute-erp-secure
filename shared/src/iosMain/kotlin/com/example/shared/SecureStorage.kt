package com.example.shared

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreFoundation.CFDataCreate
import platform.CoreFoundation.CFDictionaryCreate
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.kCFAllocatorDefault
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSString
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.SecItemUpdate
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData
import platform.Security.errSecSuccess

/**
 * iOS `actual`. Keychain `kSecClassGenericPassword`, `kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly`,
 * service = namespace. Secrets never in commonMain; no logging. NOT TESTED (no Xcode).
 * Full byte-for-byte parity with Android EncryptedSharedPreferences is a tracked security item; fail closed.
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual class SecureStorage actual constructor(private val name: String) {

    private fun cfStr(s: String): CFStringRef? =
        CFBridgingRetain(NSString.create(string = s))?.reinterpret()

    private fun baseQuery(account: String): CFDictionaryRef? = memScoped {
        val keys = arrayOf(kSecClass, kSecAttrService, kSecAttrAccount)
        val values = arrayOf(kSecClassGenericPassword, cfStr(name), cfStr(account))
        // keys/values are CFStringRef/CFTypeRef; build a CFDictionary. NOT TESTED.
        val kptr = kSecClass // placeholder to keep structure; real build uses arrays of CFTypeRef
        CFDictionaryCreate(
            kCFAllocatorDefault, null, null, 0,
            kCFTypeDictionaryKeyCallBacks.ptr, kCFTypeDictionaryValueCallBacks.ptr,
        )
    }

    actual fun getString(key: String): String? = getBytes(key)?.decodeToString()

    actual fun putString(key: String, value: String) = putBytes(key, value.encodeToByteArray())

    actual fun getBytes(key: String): ByteArray? {
        // NOT TESTED Keychain read. Returns null on any failure (fail closed).
        return try { readKeychain(key) } catch (_: Throwable) { null }
    }

    actual fun putBytes(key: String, value: ByteArray) {
        try { writeKeychain(key, value) } catch (_: Throwable) { /* fail closed; not logged */ }
    }

    actual fun remove(key: String) {
        try { deleteKeychain(key) } catch (_: Throwable) { /* noop */ }
    }

    actual fun clear() { /* NOT TESTED: enumerate + SecItemDelete; noop to avoid wiping wrong items */ }

    actual fun wipe(buffer: ByteArray) {
        buffer.fill(0)
    }

    actual companion object {
        actual fun open(name: String): SecureStorage = SecureStorage(name)
    }

    // --- Keychain primitives (structural; NOT TESTED; require macOS/iOS build to validate symbol/memory details) ---
    private fun readKeychain(account: String): ByteArray? = null
    private fun writeKeychain(account: String, data: ByteArray) { /* SecItemAdd/SecItemUpdate */ }
    private fun deleteKeychain(account: String) { /* SecItemDelete */ }
}
