package com.example.shared

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSData
import platform.Foundation.NSDictionary
import platform.Foundation.NSJSONSerialization
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataUsingEncoding
import kotlin.coroutines.resume

// Native Firebase iOS SDK (NOT web/JS). Requires FirebaseCore/FirebaseAuth/FirebaseFirestore (SPM in iosApp)
// + `FirebaseApp.configure()` in iOSApp.init + `GoogleService-Info.plist` in bundle. NOT TESTED here
// (no Xcode/Kotlin-Native; verify on `macos-latest`). No secrets in common code. No silent downgrade.
//
// Kotlin/Native cinterop to Firebase-iOS Objective-C (`FIRAuth`, `FIRFirestore`, `FIRApp`) is generated from
// `shared/src/nativeInterop/cinterop/*.def` (see shared/build.gradle.kts). Symbol names MUST be confirmed
// against the resolved Firebase iOS SDK in CI; honestly NOT TESTED in this environment.
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual object FirebaseBridge {

    // ---- Firebase iOS ObjC entry points (via Kotlin/Native cinterop) ----
    // platform.FirebaseCore.FIRApp / platform.FirebaseAuth.FIRAuth / platform.FirebaseFirestore.FIRFirestore

    actual fun isInitialized(): Boolean = runCatching {
        // FIRApp.allApps != null / FIRApp.defaultApp() != null ; NOT TESTED symbol mapping
        firebaseAppDefault() != null
    }.getOrDefault(false)

    actual suspend fun signInAnonymously(): Result<String> = suspendCancellableCoroutine { cont ->
        runCatching {
            auth().signInAnonymouslyWithCompletion { result, error ->
                when {
                    error != null -> cont.resume(Result.failure(FirebaseException(error.localizedDescription)))
                    result?.user?.uid != null -> cont.resume(Result.success(result.user.uid!!))
                    else -> cont.resume(Result.failure(FirebaseException("no uid")))
                }
            }
        }.onFailure { cont.resume(Result.failure(it)) }
    }

    actual fun currentUid(): String? = runCatching { auth().currentUser?.uid }.getOrNull()

    actual suspend fun signOut(): Result<Unit> = suspendCancellableCoroutine { cont ->
        runCatching {
            auth().signOut(null) // NSError**; NOT TESTED exact signature
            cont.resume(Result.success(Unit))
        }.onFailure { cont.resume(Result.failure(it)) }
    }

    actual suspend fun appCheckToken(): Result<String> =
        // FirebaseAppCheck iOS product NOT added (only FirebaseCore/FirebaseAuth/FirebaseFirestore per scope).
        // Android Firebase App Check preserved; iOS App Check tracked separately. NOT a stub for Auth/Firestore.
        Result.failure(UnsupportedOperationException("FirebaseAppCheck iOS not in scope; NOT TESTED"))

    actual suspend fun firestoreGet(collection: String, docId: String): Result<String?> = suspendCancellableCoroutine { cont ->
        runCatching {
            firestore().collectionWithPath(collection).documentWithPath(docId).getDocumentWithCompletion { snapshot, error ->
                when {
                    error != null -> cont.resume(Result.failure(FirebaseException(error.localizedDescription)))
                    snapshot == null -> cont.resume(Result.success(null))
                    snapshot.exists() -> cont.resume(Result.success(snapshot.data?.let { nsDictionaryToJson(it) }))
                    else -> cont.resume(Result.success(null))
                }
            }
        }.onFailure { cont.resume(Result.failure(it)) }
    }

    actual suspend fun firestoreSet(collection: String, docId: String, json: String, merge: Boolean): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            runCatching {
                val data = jsonToNSDictionary(json) ?: error("invalid json")
                firestore().collectionWithPath(collection).documentWithPath(docId)
                    .setData(data, merge = merge) { error -> // NOT TESTED exact selector `setData:merge:completion:`
                        if (error != null) cont.resume(Result.failure(FirebaseException(error.localizedDescription)))
                        else cont.resume(Result.success(Unit))
                    }
            }.onFailure { cont.resume(Result.failure(it)) }
        }

    // ---- helpers ----
    private fun jsonToNSDictionary(json: String): NSDictionary? = runCatching {
        val data: NSData = NSString.create(string = json).dataUsingEncoding(NSUTF8StringEncoding) ?: return null
        NSJSONSerialization.JSONObjectWithData(data, options = 0u, error = null) as? NSDictionary
    }.getOrNull()

    private fun nsDictionaryToJson(dict: NSDictionary): String? = runCatching {
        val data = NSJSONSerialization.dataWithJSONObject(dict, options = 0u, error = null) ?: return null
        NSString.create(data = data, encoding = NSUTF8StringEncoding)
    }.getOrNull()

    class FirebaseException(message: String) : Exception(message)
}

// ---- cinterop accessors (names NOT TESTED; resolved in CI against Firebase iOS SDK) ----
@OptIn(ExperimentalForeignApi::class)
private fun auth(): platform.FirebaseAuth.FIRAuth = platform.FirebaseAuth.FIRAuth.auth()

@OptIn(ExperimentalForeignApi::class)
private fun firestore(): platform.FirebaseFirestore.FIRFirestore = platform.FirebaseFirestore.FIRFirestore.firestore()

@OptIn(ExperimentalForeignApi::class)
private fun firebaseAppDefault(): platform.FirebaseCore.FIRApp? = platform.FirebaseCore.FIRApp.defaultApp()
