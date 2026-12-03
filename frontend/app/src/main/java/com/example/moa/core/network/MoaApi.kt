package com.example.moa.core.network

import com.example.moa.core.network.model.BankConnectRequest
import com.example.moa.core.network.model.BankConnectResponse
import com.example.moa.core.network.model.CreatePocketRequest
import com.example.moa.core.network.model.FcmTokenRequest
import com.example.moa.core.network.model.HealthResponse
import com.example.moa.core.network.model.LogoutRequest
import com.example.moa.core.network.model.MoveTransactionRequest
import com.example.moa.core.network.model.NetworkBank
import com.example.moa.core.network.model.NetworkBankAccount
import com.example.moa.core.network.model.NetworkCurrency
import com.example.moa.core.network.model.NetworkExchangeRate
import com.example.moa.core.network.model.NetworkMonthlySummary
import com.example.moa.core.network.model.NetworkRateProvider
import com.example.moa.core.network.model.NetworkPocket
import com.example.moa.core.network.model.NetworkProfile
import com.example.moa.core.network.model.NetworkTransaction
import com.example.moa.core.network.model.NetworkUser
import com.example.moa.core.network.model.SyncResponse
import com.example.moa.core.network.model.UpdatePocketRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * moa-backend endpoints for a logged-in user. `Authorization: Bearer <idToken>` is added by
 * [com.example.moa.core.network.interceptor.AuthTokenInterceptor]; an expired token is refreshed
 * by [com.example.moa.core.network.interceptor.TokenAuthenticator].
 * Sign up / log in / refresh live in [AuthApi].
 */
interface MoaApi {

    /** No login needed — checks the server is reachable. */
    @GET("health")
    suspend fun health(): HealthResponse

    // ---- Me ----

    @GET("me")
    suspend fun getMe(): NetworkUser

    /** Profile page in one call: user, counts and connected bank accounts. */
    @GET("me/profile")
    suspend fun getProfile(): NetworkProfile

    /** Save this phone's FCM token so the backend can send budget alerts. 204. */
    @POST("me/fcm-token")
    suspend fun saveFcmToken(@Body body: FcmTokenRequest)

    /** Stop budget pushes to this phone. The app then deletes its saved tokens. 204. */
    @POST("auth/logout")
    suspend fun logOut(@Body body: LogoutRequest)

    // ---- Bank ----

    /** Banks for the Connect Bank picker. */
    @GET("banks")
    suspend fun getBanks(): List<NetworkBank>

    /** One login = one account/card. Creates default pockets and imports this month's payments. */
    @POST("bank/connect")
    suspend fun connectBank(@Body body: BankConnectRequest): BankConnectResponse

    @GET("bank/accounts")
    suspend fun getBankAccounts(): List<NetworkBankAccount>

    /** Stop syncing one account. Its imported payments stay. 204, 404 if not connected. */
    @DELETE("bank/accounts/{id}")
    suspend fun disconnectBankAccount(@Path("id") accountId: String)

    /** Pull new payments from the bank right now. */
    @POST("sync")
    suspend fun sync(): SyncResponse

    // ---- Pockets ----

    /** Pockets with this month's `spent` and `percentUsed`. Creates the defaults on first call. */
    @GET("pockets")
    suspend fun getPockets(): List<NetworkPocket>

    @POST("pockets")
    suspend fun createPocket(@Body body: CreatePocketRequest): NetworkPocket

    /** Rename a pocket and/or change its monthly budget. */
    @PATCH("pockets/{id}")
    suspend fun updatePocket(@Path("id") pocketId: String, @Body body: UpdatePocketRequest): NetworkPocket

    /** Spending per pocket for one month ("2026-11"), counted from that month's payments. */
    @GET("summary")
    suspend fun getSummary(@Query("month") month: String): NetworkMonthlySummary

    // ---- Transactions ----

    /** Newest first. Pass [pocketId] to get only one pocket's transactions. */
    @GET("transactions")
    suspend fun getTransactions(@Query("pocketId") pocketId: String? = null): List<NetworkTransaction>

    /** Move a payment to another pocket; the backend learns the merchant for next time. 204. */
    @PATCH("transactions/{id}")
    suspend fun moveTransaction(@Path("id") transactionId: String, @Body body: MoveTransactionRequest)

    // ---- Exchange rates ----

    /** Every currency with a rate, sorted by code (KRW itself excluded). */
    @GET("currencies")
    suspend fun getCurrencies(): List<NetworkCurrency>

    /** Rate source code → name (central banks, the ECB, …). Rarely changes: fetch once. */
    @GET("rates/providers")
    suspend fun getRateProviders(): List<NetworkRateProvider>

    /** 1 KRW in [currency], plus each source's own rate. 404 unknown currency, 503 rates unavailable. */
    @GET("rates/{currency}")
    suspend fun getRate(@Path("currency") currency: String): NetworkExchangeRate
}
