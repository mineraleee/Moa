package com.example.moa.core.network

import com.example.moa.core.network.model.AuthResponse
import com.example.moa.core.network.model.ForgotPasswordRequest
import com.example.moa.core.network.model.LoginRequest
import com.example.moa.core.network.model.RefreshRequest
import com.example.moa.core.network.model.ResetPasswordRequest
import com.example.moa.core.network.model.SignUpRequest
import com.example.moa.core.network.model.TokenResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * moa-backend endpoints that need NO token (sign up, log in, refresh).
 * Uses its own OkHttp client without the auth interceptor/authenticator, so a failing refresh
 * can never trigger another refresh.
 */
interface AuthApi {

    /** 201 + tokens. 400 bad input, 409 "This email is already registered". */
    @POST("auth/signup")
    suspend fun signUp(@Body body: SignUpRequest): AuthResponse

    /** 200 + tokens. 401 "Wrong email or password". */
    @POST("auth/login")
    suspend fun logIn(@Body body: LoginRequest): AuthResponse

    /**
     * Step 1 of "Forgot password?": the backend creates a 6-digit code (mock: printed in its
     * console, valid 10 min). Always 204, even if no account uses the email.
     */
    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest)

    /** Step 2: code + new password. 204, or 400 "Wrong or expired code" (5 tries max). */
    @POST("auth/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequest)

    /**
     * Trade the refresh token for a new idToken. 401 = the user must log in again.
     * Blocking [Call] on purpose: it runs inside OkHttp's Authenticator (already a background thread).
     */
    @POST("auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<TokenResponse>
}
