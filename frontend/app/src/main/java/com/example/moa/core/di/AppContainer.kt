package com.example.moa.core.di

import android.content.Context
import com.example.moa.core.data.NotificationReadStore
import com.example.moa.core.data.repository.AuthRepository
import com.example.moa.core.data.repository.BankRepository
import com.example.moa.core.data.repository.ExchangeRateRepository
import com.example.moa.core.data.repository.NetworkExchangeRateRepository
import com.example.moa.core.data.repository.NetworkAuthRepository
import com.example.moa.core.data.repository.NetworkBankRepository
import com.example.moa.core.data.repository.NetworkPocketRepository
import com.example.moa.core.data.repository.NetworkProfileRepository
import com.example.moa.core.data.repository.NetworkTransactionRepository
import com.example.moa.core.data.repository.PocketRepository
import com.example.moa.core.data.repository.ProfileRepository
import com.example.moa.core.data.repository.TransactionRepository
import com.example.moa.core.data.session.SessionStore
import com.example.moa.core.network.AuthApi
import com.example.moa.core.network.MoaApi
import com.example.moa.core.network.NetworkModule
import com.example.moa.core.data.repository.NetworkPushRepository
import com.example.moa.core.data.repository.PushRepository
import com.example.moa.core.push.FirebasePushTokenProvider
import com.example.moa.core.push.PushTokenProvider

//Minimal manual dependency container (no Hilt yet).
//Call [init] once from Application.onCreate; everything else is created lazily, once.
object AppContainer {
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val sessionStore: SessionStore by lazy { SessionStore(appContext) }

    private val authApi: AuthApi by lazy { NetworkModule.createAuthApi() }

    private val moaApi: MoaApi by lazy { NetworkModule.createMoaApi(sessionStore, authApi) }

    /** Shared with MoaMessagingService, which stores the token FCM hands out. */
    val pushTokenProvider: PushTokenProvider by lazy { FirebasePushTokenProvider(appContext) }

    val pushRepository: PushRepository by lazy { NetworkPushRepository(moaApi, pushTokenProvider, sessionStore) }

    val authRepository: AuthRepository by lazy {
        NetworkAuthRepository(authApi, moaApi, sessionStore, pushTokenProvider)
    }

    val profileRepository: ProfileRepository by lazy { NetworkProfileRepository(moaApi) }

    val bankRepository: BankRepository by lazy { NetworkBankRepository(moaApi) }

    val pocketRepository: PocketRepository by lazy { NetworkPocketRepository(moaApi) }

    val transactionRepository: TransactionRepository by lazy { NetworkTransactionRepository(moaApi) }

    val exchangeRateRepository: ExchangeRateRepository by lazy { NetworkExchangeRateRepository(moaApi) }

    val notificationReadStore: NotificationReadStore by lazy { NotificationReadStore(appContext) }
}
