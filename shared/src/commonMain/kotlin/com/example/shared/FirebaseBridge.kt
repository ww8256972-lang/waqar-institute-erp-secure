package com.example.shared

/**
 * Firebase bridge. Android `actual` wraps Firebase-Android (Auth/Firestore/App Check); iOS `actual`
 * targets the Firebase iOS SDK (`GoogleService-Info.plist` not required to build; added later).
 * No backend behavior change; no secrets in common code; no mocks. iOS parity NOT TESTED.
 */
expect object FirebaseBridge {
    /** True if Firebase was successfully initialized on this platform. */
    fun isInitialized(): Boolean

    /** Sign in anonymously; returns success/failure. Does not fabricate auth. */
    suspend fun signInAnonymously(): Result<String>

    /** Current Firebase Auth uid, or null if signed out / uninitialized. */
    fun currentUid(): String?

    /** Sign out. */
    suspend fun signOut(): Result<Unit>

    /** Firebase App Check token (Play Integrity on Android / App Attest on iOS); empty if unavailable. */
    suspend fun appCheckToken(): Result<String>

    /** Read a document; returns raw serialized JSON string or null if missing. */
    suspend fun firestoreGet(collection: String, docId: String): Result<String?>

    /** Write a document (merge). */
    suspend fun firestoreSet(collection: String, docId: String, json: String, merge: Boolean): Result<Unit>
}
