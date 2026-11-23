package com.example.moa.core.network.interceptor

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.TimeUnit

/**
 * Adds `Authorization: Bearer <Firebase ID token>` to every request.
 *
 * OkHttp runs interceptors on a background thread, so blocking on the token task is fine here.
 * Firebase caches the token and refreshes it automatically when it is about to expire.
 * Without a signed-in user the request is sent as-is and the backend answers 401.
 */
class FirebaseAuthInterceptor(
    private val auth: FirebaseAuth,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val user = auth.currentUser ?: return chain.proceed(chain.request())

        val token = runCatching {
            Tasks.await(user.getIdToken(false), TOKEN_TIMEOUT_SECONDS, TimeUnit.SECONDS).token
        }.getOrNull() ?: return chain.proceed(chain.request())

        val authorized = chain.request().newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authorized)
    }

    private companion object {
        const val TOKEN_TIMEOUT_SECONDS = 15L
    }
}
