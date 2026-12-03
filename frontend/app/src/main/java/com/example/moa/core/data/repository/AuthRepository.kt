package com.example.moa.core.data.repository

import com.example.moa.core.data.mapper.toDomain
import com.example.moa.core.data.session.Session
import com.example.moa.core.data.session.SessionStore
import com.example.moa.core.model.User
import com.example.moa.core.network.AuthApi
import com.example.moa.core.network.MoaApi
import com.example.moa.core.network.apiCall
import com.example.moa.core.network.model.AuthResponse
import com.example.moa.core.network.model.ForgotPasswordRequest
import com.example.moa.core.network.model.LoginRequest
import com.example.moa.core.network.model.LogoutRequest
import com.example.moa.core.network.model.ResetPasswordRequest
import com.example.moa.core.network.model.SignUpRequest
import com.example.moa.core.push.PushTokenProvider

/** Email/password accounts handled by moa-backend (/auth/…). */
interface AuthRepository {
    val isLoggedIn: Boolean

    /** The logged-in user, or null. */
    val currentUser: User?

    /** POST /auth/login. On success the session (tokens + user) is saved. */
    suspend fun logIn(email: String, password: String): Result<User>

    /** POST /auth/signup — creates the account and logs in. */
    suspend fun signUp(name: String, email: String, password: String): Result<User>

    /** POST /auth/logout, then forgets the session (even if the call fails). */
    suspend fun logOut()

    /** Forgot password, step 1: ask for a 6-digit reset code for [email]. */
    suspend fun requestPasswordReset(email: String): Result<Unit>

    /** Forgot password, step 2: set [newPassword] with the [code]. The user then logs in again. */
    suspend fun resetPassword(email: String, code: String, newPassword: String): Result<Unit>
}

class NetworkAuthRepository(
    private val authApi: AuthApi,
    private val moaApi: MoaApi,
    private val sessionStore: SessionStore,
    private val pushTokenProvider: PushTokenProvider,
) : AuthRepository {

    override val isLoggedIn: Boolean get() = sessionStore.isLoggedIn

    override val currentUser: User? get() = sessionStore.current?.user

    override suspend fun logIn(email: String, password: String): Result<User> =
        apiCall { authApi.logIn(LoginRequest(email.trim(), password)) }.map { it.saveSession() }

    override suspend fun signUp(name: String, email: String, password: String): Result<User> =
        apiCall { authApi.signUp(SignUpRequest(name.trim(), email.trim(), password)) }.map { it.saveSession() }

    override suspend fun logOut() {
        // Send this phone's FCM token so the backend stops pushing this user's alerts here.
        val fcmToken = pushTokenProvider.currentToken().orEmpty()
        apiCall { moaApi.logOut(LogoutRequest(fcmToken = fcmToken)) }
        sessionStore.clear()
    }

    override suspend fun requestPasswordReset(email: String): Result<Unit> =
        apiCall { authApi.forgotPassword(ForgotPasswordRequest(email.trim())) }

    override suspend fun resetPassword(email: String, code: String, newPassword: String): Result<Unit> =
        apiCall { authApi.resetPassword(ResetPasswordRequest(email.trim(), code.trim(), newPassword)) }

    private fun AuthResponse.saveSession(): User {
        val user = user.toDomain()
        sessionStore.save(Session(idToken = idToken, refreshToken = refreshToken, user = user))
        return user
    }
}
