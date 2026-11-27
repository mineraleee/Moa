package com.example.moa.core.network

import com.example.moa.BuildConfig
import com.example.moa.core.data.session.SessionStore
import com.example.moa.core.network.interceptor.AuthTokenInterceptor
import com.example.moa.core.network.interceptor.TokenAuthenticator
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** Builds the HTTP stack for moa-backend. */
object NetworkModule {

    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    /** Endpoints without a token (sign up, log in, refresh). */
    fun createAuthApi(): AuthApi = retrofit(baseClient()).create(AuthApi::class.java)

    /** Endpoints of a logged-in user: adds the token and refreshes it on 401. */
    fun createMoaApi(sessionStore: SessionStore, authApi: AuthApi): MoaApi {
        val client = baseClient().newBuilder()
            .addInterceptor(AuthTokenInterceptor(sessionStore))
            .authenticator(TokenAuthenticator(sessionStore, authApi))
            .build()
        return retrofit(client).create(MoaApi::class.java)
    }

    private fun baseClient(): OkHttpClient = OkHttpClient.Builder()
        .apply {
            if (BuildConfig.DEBUG) {
                // Logs method, URL, status and body in Logcat (tag "okhttp.OkHttpClient").
                // Never log the Authorization header.
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                        redactHeader("Authorization")
                    }
                )
            }
        }
        // /bank/connect waits for the bank mock on Render, which can take arnd 1 min to wake up.
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun retrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
}
