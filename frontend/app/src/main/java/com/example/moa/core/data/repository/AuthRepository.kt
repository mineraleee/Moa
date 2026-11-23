package com.example.moa.core.data.repository

import android.util.Log
import com.example.moa.BuildConfig
import com.example.moa.core.network.ApiException
import com.example.moa.core.network.toApiError
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

/** Firebase login. moa-backend identifies users by their Firebase ID token. */
interface AuthRepository {
    val isSignedIn: Boolean

    /** Display name of the signed-in user, or null (e.g. anonymous). */
    val displayName: String?

    /** Make sure a Firebase user exists so backend calls carry a valid ID token. */
    suspend fun ensureSignedIn(): Result<Unit>

    fun signOut()
}

/**
 * TEMPORARY: email/password login isn't built yet, so [ensureSignedIn] signs in anonymously.
 * The anonymous user persists across app restarts until [signOut]. TODO
 */
class FirebaseAuthRepository(
    private val auth: FirebaseAuth,
) : AuthRepository {

    override val isSignedIn: Boolean get() = auth.currentUser != null

    override val displayName: String? get() = auth.currentUser?.displayName?.takeIf { it.isNotBlank() }

    override suspend fun ensureSignedIn(): Result<Unit> = runCatching {
        if (auth.currentUser == null) {
            auth.signInAnonymously().await()
        }
        if (BuildConfig.DEBUG) logIdTokenForDebugging()
        Unit
    }.recoverCatching { throw ApiException(it.toApiError()) }

    override fun signOut() = auth.signOut()

    /** DEBUG BUILDS ONLY: prints uid + ID token to Logcat (tag "MoaAuth"). Token valid ~1 hour. */
    private suspend fun logIdTokenForDebugging() {
        val user = auth.currentUser ?: return
        val token = runCatching { user.getIdToken(false).await().token }.getOrNull() ?: return
        Log.d(TAG, "uid=${user.uid}")
        Log.d(TAG, "idToken=$token")
    }

    private companion object {
        const val TAG = "MoaAuth"
    }
}
