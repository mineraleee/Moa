package com.example.moa.core.network.interceptor

import com.example.moa.core.data.session.SessionStore
import com.example.moa.core.network.AuthApi
import com.example.moa.core.network.model.RefreshRequest
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * Called by OkHttp when moa-backend answers 401 (the idToken lasts only 1 hour).
 *
 * 1. Trades the refresh token at POST /auth/refresh for a new idToken,
 * 2. saves it, and 3. retries the original request once with the new token.
 *
 * If the refresh token is rejected, the session is expired → the app goes back to Login.
 * Synchronized so parallel 401s refresh only once; the others reuse the new token.
 */
class TokenAuthenticator(
    private val sessionStore: SessionStore,
    private val authApi: AuthApi,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Already retried with a fresh token and still 401 → give up.
        if (response.priorResponse != null) return null

        val failedToken = response.request.bearerToken() ?: return null

        synchronized(this) {
            val session = sessionStore.current ?: return null

            // Another request refreshed while we were waiting → just retry with the new token.
            if (session.idToken != failedToken) return response.request.withBearer(session.idToken)

            val refreshResponse = try {
                authApi.refresh(RefreshRequest(session.refreshToken)).execute()
            } catch (e: Exception) {
                // Network problem: keep the session (it may work later), only this request fails.
                return null
            }

            if (!refreshResponse.isSuccessful) {
                // 400/401: the refresh token is no longer valid → the user must log in again.
                if (refreshResponse.code() in 400..499) sessionStore.expire()
                return null
            }

            val tokens = refreshResponse.body() ?: return null
            sessionStore.updateTokens(tokens.idToken, tokens.refreshToken)
            return response.request.withBearer(tokens.idToken)
        }
    }
}
