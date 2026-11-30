package com.example.moa.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class SignUpRequest(val name: String, val email: String, val password: String)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class ForgotPasswordRequest(val email: String)

@Serializable
data class ResetPasswordRequest(val email: String, val code: String, val newPassword: String)

/** [fcmToken] is optional: "" (omitted) until the app registers for push notifications. */
@Serializable
data class LogoutRequest(val fcmToken: String = "")

@Serializable
data class NetworkUser(val uid: String, val name: String, val email: String)

/** Response of /auth/signup (201) and /auth/login (200). */
@Serializable
data class AuthResponse(
    val user: NetworkUser,
    val idToken: String,
    val refreshToken: String,
    /** Seconds until [idToken] expires (3600). */
    val expiresIn: Long,
)

/** Response of /auth/refresh. */
@Serializable
data class TokenResponse(val idToken: String, val refreshToken: String, val expiresIn: Long)
