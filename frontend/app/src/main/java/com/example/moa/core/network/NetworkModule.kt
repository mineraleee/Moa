package com.example.moa.core.network

import com.example.moa.BuildConfig
import com.example.moa.core.network.interceptor.FirebaseAuthInterceptor
import com.google.firebase.auth.FirebaseAuth
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {

    /** Shared JSON config: tolerate new fields the backend may add later. */
    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    fun createMoaApi(auth: FirebaseAuth): MoaApi {
        val client = OkHttpClient.Builder()
            .addInterceptor(FirebaseAuthInterceptor(auth))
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
            // /bank/connect waits for the bank mock on Render, which can take ~1 min to wake up.
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MoaApi::class.java)
    }
}
