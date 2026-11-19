package com.example.moa.core.model

import androidx.annotation.DrawableRes

data class Currency(
    val code: String,
    val symbol: String,
    val country: String,
    val perKrw: Double,
    val decimals: Int = 0,
)

enum class RemittanceProviderType { BANK, REMITTANCE_APP }

data class RemittanceProvider(
    val id: String,
    val name: String,
    val type: RemittanceProviderType,
    @param:DrawableRes val logo: Int,
    val rateMargin: Double,
    val feeKrw: Long,
)

//Result of sending [sendAmount] through a provider.
data class RemittanceQuote(
    val provider: RemittanceProvider,
    val rate: Double,
    val receiveAmount: Double,
)
