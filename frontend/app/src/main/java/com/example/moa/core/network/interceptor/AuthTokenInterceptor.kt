package com.example.moa.core.network.interceptor

import com.example.moa.core.data.session.SessionStore
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

/**
 * Adds `Authorization: Bearer <idToken>` from the saved session to every MoaApi request.
 * Without a session the request goes out unchanged and the backend answers 401.
 */
class AuthTokenInterceptor(
    private val sessionStore: SessionStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = sessionStore.current?.idToken
        if (token == null || request.header(AUTHORIZATION) != null) return chain.proceed(request)
        return chain.proceed(request.withBearer(token))
    }
}

internal const val AUTHORIZATION = "Authorization"

internal fun Request.withBearer(token: String): Request =
    newBuilder().header(AUTHORIZATION, "Bearer $token").build()

internal fun Request.bearerToken(): String? = header(AUTHORIZATION)?.removePrefix("Bearer ")
