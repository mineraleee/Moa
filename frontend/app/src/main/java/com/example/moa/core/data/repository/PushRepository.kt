package com.example.moa.core.data.repository

import com.example.moa.core.data.session.SessionStore
import com.example.moa.core.network.MoaApi
import com.example.moa.core.network.apiCall
import com.example.moa.core.network.model.FcmTokenRequest
import com.example.moa.core.push.PushTokenProvider

/** Tells moa-backend where to send push notifications for the logged-in user. */
interface PushRepository {
    /** Fetch this phone's FCM token and save it on the backend (POST /me/fcm-token). */
    suspend fun registerThisDevice(): Result<Unit>

    suspend fun registerToken(token: String): Result<Unit>
}

class NetworkPushRepository(
    private val api: MoaApi,
    private val tokenProvider: PushTokenProvider,
    private val sessionStore: SessionStore,
) : PushRepository {

    override suspend fun registerThisDevice(): Result<Unit> {
        val token = tokenProvider.currentToken()
            ?: return Result.failure(IllegalStateException("FCM token not available"))
        return registerToken(token)
    }

    override suspend fun registerToken(token: String): Result<Unit> {
        // Logged out: the token is sent after the next login instead
        if (!sessionStore.isLoggedIn) return Result.success(Unit)
        return apiCall { api.saveFcmToken(FcmTokenRequest(token)) }
    }
}
