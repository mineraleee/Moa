package com.example.moa.feature.currency

import androidx.lifecycle.ViewModel
import com.example.moa.R
import com.example.moa.core.model.Currency
import com.example.moa.core.model.RemittanceProvider
import com.example.moa.core.model.RemittanceProviderType
import com.example.moa.core.model.RemittanceQuote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ProviderFilter { ALL, REMITTANCE_APPS, BANKS }

data class CurrencyUiState(
    val amountInput: String,
    val foreignCurrency: Currency,
    val isSendingKrw: Boolean,
    val foreignCurrencies: List<Currency>,
    val providers: List<RemittanceProvider>,
    val filter: ProviderFilter,
) {
    val sendCurrency: Currency get() = if (isSendingKrw) Krw else foreignCurrency
    val receiveCurrency: Currency get() = if (isSendingKrw) foreignCurrency else Krw

    val amount: Double get() = amountInput.toDoubleOrNull() ?: 0.0

    val quotes: List<RemittanceQuote>
        get() = providers
            .filter {
                when (filter) {
                    ProviderFilter.ALL -> true
                    ProviderFilter.REMITTANCE_APPS -> it.type == RemittanceProviderType.REMITTANCE_APP
                    ProviderFilter.BANKS -> it.type == RemittanceProviderType.BANK
                }
            }
            .map { quote(it) }
            .sortedByDescending { it.receiveAmount }

    private fun quote(provider: RemittanceProvider): RemittanceQuote {
        val amountKrw = amount / sendCurrency.perKrw
        val afterFeeKrw = (amountKrw - provider.feeKrw).coerceAtLeast(0.0)
        val rate = receiveCurrency.perKrw / sendCurrency.perKrw * provider.rateMargin
        return RemittanceQuote(
            provider = provider,
            rate = rate,
            receiveAmount = afterFeeKrw * receiveCurrency.perKrw * provider.rateMargin,
        )
    }
}

class CurrencyViewModel : ViewModel() {

    // TODO: fetch currencies, live rates and providers from the API.
    private val _uiState = MutableStateFlow(MockCurrencyState)
    val uiState: StateFlow<CurrencyUiState> = _uiState.asStateFlow()

    fun onAmountChange(input: String) = _uiState.update {
        it.copy(amountInput = input.filter(Char::isDigit).trimStart('0').take(MAX_DIGITS))
    }

    fun onForeignCurrencyChange(currency: Currency) = _uiState.update { it.copy(foreignCurrency = currency) }

    /** Flip between KRW → foreign and foreign → KRW. */
    fun onSwapClick() = _uiState.update { it.copy(isSendingKrw = !it.isSendingKrw) }

    fun onFilterChange(filter: ProviderFilter) = _uiState.update { it.copy(filter = filter) }

    private companion object {
        const val MAX_DIGITS = 12
    }
}

/** The fixed side of every conversion. */
val Krw = Currency(code = "KRW", symbol = "₩", country = "South Korea", perKrw = 1.0)
private val Idr = Currency(code = "IDR", symbol = "Rp", country = "Indonesia", perKrw = 11.6)

internal val MockCurrencyState = CurrencyUiState(
    amountInput = "1000000",
    foreignCurrency = Idr,
    isSendingKrw = true,
    foreignCurrencies = listOf(
        Idr,
        Currency(code = "VND", symbol = "₫", country = "Vietnam", perKrw = 17.9),
        Currency(code = "PHP", symbol = "₱", country = "Philippines", perKrw = 0.042, decimals = 2),
        Currency(code = "USD", symbol = "$", country = "United States", perKrw = 0.00072, decimals = 2),
        Currency(code = "JPY", symbol = "¥", country = "Japan", perKrw = 0.11),
    ),
    providers = listOf(
        RemittanceProvider(
            id = "hana",
            name = "Hana Bank",
            type = RemittanceProviderType.BANK,
            logo = R.drawable.img_bank_hana,
            rateMargin = 0.99569,
            feeKrw = 5_000,
        ),
        RemittanceProvider(
            id = "hanpass",
            name = "Hanpass",
            type = RemittanceProviderType.REMITTANCE_APP,
            logo = R.drawable.img_hanpass,
            rateMargin = 0.99,
            feeKrw = 3_000,
        ),
    ),
    filter = ProviderFilter.ALL,
)
