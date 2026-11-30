package com.example.moa.feature.currency

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.core.data.repository.ExchangeRateRepository
import com.example.moa.core.di.AppContainer
import com.example.moa.core.model.Currency
import com.example.moa.core.model.ExchangeRate
import com.example.moa.core.model.RateSource
import com.example.moa.core.network.ApiError
import com.example.moa.core.network.apiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the receiver gets through one official rate source. */
data class RateQuote(
    val source: RateSource,
    /** 1 [CurrencyUiState.sendCurrency] = [rate] [CurrencyUiState.receiveCurrency]. */
    val rate: Double,
    val receiveAmount: Double,
    /** Highest receive amount of all sources. */
    val isBest: Boolean,
)

/**
 * Moa only converts to or from Korean won: one side is always [Currency.KRW],
 * the other is the chosen [foreignCurrency]. Swapping just flips the direction.
 * Rates come from GET /rates/{currency} as "1 KRW = x foreign".
 */
data class CurrencyUiState(
    /** Raw digits typed by the user, e.g. "1000000". */
    val amountInput: String = "1000000",
    val foreignCurrency: Currency = DEFAULT_FOREIGN,
    /** true = KRW → foreign (default), false = foreign → KRW. */
    val isSendingKrw: Boolean = true,
    /** From GET /currencies (KRW excluded). */
    val foreignCurrencies: List<Currency> = emptyList(),
    /** Rate for [foreignCurrency]; null while loading or after an error. */
    val exchangeRate: ExchangeRate? = null,
    val isLoading: Boolean = true,
    val error: ApiError? = null,
) {
    val sendCurrency: Currency get() = if (isSendingKrw) Currency.KRW else foreignCurrency
    val receiveCurrency: Currency get() = if (isSendingKrw) foreignCurrency else Currency.KRW

    val amount: Double get() = amountInput.toDoubleOrNull() ?: 0.0

    /** Blended market rate in the current direction (1 send = x receive). */
    val marketRate: Double? get() = exchangeRate?.rate?.let(::directional)

    /** One quote per official source, best deal first. */
    val quotes: List<RateQuote>
        get() {
            val sources = exchangeRate?.sources.orEmpty().filter { it.rate > 0 }
            val sorted = sources
                .map { source ->
                    val rate = directional(source.rate)
                    RateQuote(source = source, rate = rate, receiveAmount = amount * rate, isBest = false)
                }
                .sortedByDescending { it.receiveAmount }
            // Only call one "best" when there is something to compare it with.
            return if (sorted.size > 1) sorted.mapIndexed { i, q -> q.copy(isBest = i == 0) } else sorted
        }

    /** API rates are "1 KRW = x foreign"; foreign → KRW is the inverse. */
    private fun directional(krwToForeign: Double): Double =
        if (isSendingKrw) krwToForeign else if (krwToForeign > 0) 1 / krwToForeign else 0.0

    companion object {
        val DEFAULT_FOREIGN = Currency.of(code = "IDR", name = "Indonesian Rupiah")
    }
}

class CurrencyViewModel(
    private val exchangeRateRepository: ExchangeRateRepository = AppContainer.exchangeRateRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CurrencyUiState())
    val uiState: StateFlow<CurrencyUiState> = _uiState.asStateFlow()

    /** Rates already fetched in this session, by currency code (switching back is instant). */
    private val rateCache = mutableMapOf<String, ExchangeRate>()

    init {
        loadCurrencies()
    }

    fun onAmountChange(input: String) = _uiState.update {
        it.copy(amountInput = input.filter(Char::isDigit).trimStart('0').take(MAX_DIGITS))
    }

    fun onForeignCurrencyChange(currency: Currency) {
        if (currency.code == _uiState.value.foreignCurrency.code) return
        _uiState.update { it.copy(foreignCurrency = currency, exchangeRate = null, error = null) }
        loadRate(currency.code)
    }

    /** Flip between KRW → foreign and foreign → KRW (same rate, inverted). */
    fun onSwapClick() = _uiState.update { it.copy(isSendingKrw = !it.isSendingKrw) }

    fun onRetry() {
        _uiState.update { it.copy(error = null) }
        if (_uiState.value.foreignCurrencies.isEmpty()) loadCurrencies() else loadRate(_uiState.value.foreignCurrency.code)
    }

    private fun loadCurrencies() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            exchangeRateRepository.getCurrencies()
                .onSuccess { currencies ->
                    val current = _uiState.value.foreignCurrency
                    // Keep the current choice if available, else prefer IDR / USD, else the first one.
                    val selected = currencies.firstOrNull { it.code == current.code }
                        ?: currencies.firstOrNull { it.code == "USD" }
                        ?: currencies.firstOrNull()
                        ?: current
                    _uiState.update { it.copy(foreignCurrencies = currencies, foreignCurrency = selected) }
                    loadRate(selected.code)
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.apiError) } }
        }
    }

    private fun loadRate(code: String) {
        rateCache[code]?.let { cached ->
            _uiState.update { it.copy(exchangeRate = cached, isLoading = false, error = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = exchangeRateRepository.getRate(code)
            // The user may have picked another currency meanwhile: ignore stale answers.
            if (_uiState.value.foreignCurrency.code != code) return@launch
            result
                .onSuccess { rate ->
                    rateCache[code] = rate
                    _uiState.update { it.copy(exchangeRate = rate, isLoading = false) }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.apiError) } }
        }
    }

    private companion object {
        const val MAX_DIGITS = 12
    }
}
