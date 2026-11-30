package com.example.moa.core.data.repository

import com.example.moa.core.data.mapper.toDomain
import com.example.moa.core.model.Currency
import com.example.moa.core.model.ExchangeRate
import com.example.moa.core.network.MoaApi
import com.example.moa.core.network.apiCall
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface ExchangeRateRepository {
    /** Currencies that can be converted to/from KRW (KRW itself excluded). */
    suspend fun getCurrencies(): Result<List<Currency>>

    /** 1 KRW in [currencyCode], with each official source's rate and its name. */
    suspend fun getRate(currencyCode: String): Result<ExchangeRate>
}

class NetworkExchangeRateRepository(
    private val api: MoaApi,
) : ExchangeRateRepository {

    /** Source code → name. "Rarely changes, so fetch once and keep it"  */
    private var providerNames: Map<String, String>? = null
    private val providerNamesMutex = Mutex()

    override suspend fun getCurrencies(): Result<List<Currency>> =
        apiCall { api.getCurrencies().map { it.toDomain() } }

    override suspend fun getRate(currencyCode: String): Result<ExchangeRate> = apiCall {
        api.getRate(currencyCode).toDomain(providerNames())
    }

    /** Fetched once; if it fails, rates still show (with source codes instead of names). */
    private suspend fun providerNames(): Map<String, String> = providerNamesMutex.withLock {
        providerNames ?: runCatching { api.getRateProviders().associate { it.code to it.name } }
            .getOrNull()
            ?.also { providerNames = it }
            .orEmpty()
    }
}
