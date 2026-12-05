package com.example.shared

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

/** Android `actual`. Wraps Firebase-Android; app initializes Firebase + App Check; no secrets here. */
actual object FirebaseBridge {

    actual fun isInitialized(): Boolean = runCatching { Firebase.auth.app != null }.getOrDefault(false)

    actual suspend fun signInAnonymously(): Result<String> = runCatching {
        val result = Firebase.auth.signInAnonymously().await()
        result.user?.uid ?: error("no uid")
    }

    actual fun currentUid(): String? = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()

    actual suspend fun signOut(): Result<Unit> = runCatching { Firebase.auth.signOut() }

    actual suspend fun appCheckToken(): Result<String> = runCatching {
        com.google.firebase.appcheck.FirebaseAppCheck.getInstance().getAppCheckToken(false).await().token
    }

    actual suspend fun firestoreGet(collection: String, docId: String): Result<String?> = runCatching {
        val snap = Firebase.firestore.collection(collection).document(docId).get().await()
        snap.data?.let { org.json.JSONObject(it).toString() } // Android org.json available; common gets JSON string
    }

    actual suspend fun firestoreSet(collection: String, docId: String, json: String, merge: Boolean): Result<Unit> = runCatching {
        val map = jsonToMap(json)
        val ref = Firebase.firestore.collection(collection).document(docId)
        if (merge) ref.set(map, com.google.firebase.firestore.SetOptions.merge()).await() else ref.set(map).await()
        Unit
    }

    private fun jsonToMap(json: String): Map<String, Any?> = runCatching {
        val obj = org.json.JSONObject(json)
        val keys = obj.keys() // android org.json: keys() returns java.util.Iterator<String>, NOT Enumeration
        val result = mutableMapOf<String, Any?>()
        while (keys.hasNext()) {
            val k = keys.next()
            result[k] = obj.opt(k)
        }
        result
    }.getOrDefault(mutableMapOf())
}
