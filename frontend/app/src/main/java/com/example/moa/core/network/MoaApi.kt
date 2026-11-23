package com.example.moa.core.network

import com.example.moa.core.network.model.BankConnectRequest
import com.example.moa.core.network.model.BankConnectResponse
import com.example.moa.core.network.model.CreatePocketRequest
import com.example.moa.core.network.model.FcmTokenRequest
import com.example.moa.core.network.model.HealthResponse
import com.example.moa.core.network.model.MoveTransactionRequest
import com.example.moa.core.network.model.NetworkPocket
import com.example.moa.core.network.model.NetworkTransaction
import com.example.moa.core.network.model.SyncResponse
import com.example.moa.core.network.model.UpdatePocketRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * All moa-backend endpoints. Everything except [health] requires
 * `Authorization: Bearer <Firebase ID token>`, added by
 * [com.example.moa.core.network.interceptor.FirebaseAuthInterceptor].
 */
interface MoaApi {

    /** No login needed — checks the server is reachable. */
    @GET("health")
    suspend fun health(): HealthResponse

    // ---- Me ----

    /** Save this phone's FCM token so the backend can send budget alerts. 204 No Content. */
    @POST("me/fcm-token")
    suspend fun saveFcmToken(@Body body: FcmTokenRequest)

    // ---- Bank ----

    /** Log in to the bank, create default pockets and import this month's payments. */
    @POST("bank/connect")
    suspend fun connectBank(@Body body: BankConnectRequest): BankConnectResponse

    /** Pull new payments from the bank right now. 400 if no bank is connected yet. */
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

    // ---- Transactions ----

    /** Newest first. Pass [pocketId] to get only one pocket's transactions. */
    @GET("transactions")
    suspend fun getTransactions(@Query("pocketId") pocketId: String? = null): List<NetworkTransaction>

    /** Move a payment to another pocket; the backend learns the merchant for next time. 204. */
    @PATCH("transactions/{id}")
    suspend fun moveTransaction(@Path("id") transactionId: String, @Body body: MoveTransactionRequest)
}
