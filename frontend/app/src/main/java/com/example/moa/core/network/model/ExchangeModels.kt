package com.example.moa.core.network.model

import kotlinx.serialization.Serializable

/** GET /currencies — e.g. {"code": "IDR", "name": "Indonesian Rupiah"} */
@Serializable
data class NetworkCurrency(val code: String, val name: String)

/** GET /rates/providers — e.g. {"code": "BI", "name": "Bank Indonesia"} */
@Serializable
data class NetworkRateProvider(val code: String, val name: String)

@Serializable
data class NetworkProviderRate(
    val providerCode: String,
    val rate: Double,
    val date: String,
)

/** GET /rates/{currency} — 1 KRW in that currency, plus each official source's own rate. */
@Serializable
data class NetworkExchangeRate(
    /** Always krw. */
    val from: String,
    val to: String,
    val rate: Double,
    val date: String,
    val providers: List<NetworkProviderRate> = emptyList(),
)
