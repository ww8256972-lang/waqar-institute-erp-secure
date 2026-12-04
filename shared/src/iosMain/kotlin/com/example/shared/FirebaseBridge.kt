package com.example.shared

/**
 * iOS `actual`. Firebase iOS SDK is linked in `iosApp` (SPM/CocoaPods) with `GoogleService-Info.plist`
 * (NOT required to compile this module; added later). Kotlin/Native cinterop bindings to Firebase-iOS are
 * NOT wired here and NOT TESTED. No secrets in common code. No fake success; explicit failure is returned
 * until the Firebase-iOS cinterop + app initialization is added and verified on `macos-latest`.
 *
 * NOT silently downgraded: iOS Firebase parity is a tracked security/feature gap requiring verification.
 */
actual object FirebaseBridge {

    private val notReady: Throwable =
        UnsupportedOperationException("Firebase-iOS `actual` not yet wired (no cinterop/plist); NOT TESTED")

    actual fun isInitialized(): Boolean = false

    actual suspend fun signInAnonymously(): Result<String> = Result.failure(notReady)
    actual fun currentUid(): String? = null
    actual suspend fun signOut(): Result<Unit> = Result.failure(notReady)
    actual suspend fun appCheckToken(): Result<String> = Result.failure(notReady)
    actual suspend fun firestoreGet(collection: String, docId: String): Result<String?> = Result.failure(notReady)
    actual suspend fun firestoreSet(collection: String, docId: String, json: String, merge: Boolean): Result<Unit> =
        Result.failure(notReady)
}
