package com.example.moa.feature.currency

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaSecondaryButton
import com.example.moa.core.designsystem.component.MoaSectionHeader
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Currency
import com.example.moa.core.model.ExchangeRate
import com.example.moa.core.model.RateSource
import com.example.moa.core.ui.ApiErrorText
import com.example.moa.core.ui.rememberScrollStateFromTop
import com.example.moa.core.util.formatRate
import com.example.moa.feature.currency.component.CurrencyConverter
import com.example.moa.feature.currency.component.ProviderQuoteCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val UpdatedFormat = DateTimeFormatter.ofPattern("MMM d", Locale.US)

@Composable
fun CurrencyScreen(viewModel: CurrencyViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CurrencyContent(
        uiState = uiState,
        onAmountChange = viewModel::onAmountChange,
        onForeignCurrencyChange = viewModel::onForeignCurrencyChange,
        onSwapClick = viewModel::onSwapClick,
        onRetry = viewModel::onRetry,
    )
}

@Composable
fun CurrencyContent(
    uiState: CurrencyUiState,
    onAmountChange: (String) -> Unit,
    onForeignCurrencyChange: (Currency) -> Unit,
    onSwapClick: () -> Unit,
    onRetry: () -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.backgroundBlush)
            .imePadding()
            .verticalScroll(rememberScrollStateFromTop())
            .statusBarsPadding()
            .padding(horizontal = spacing.screenHorizontal),
    ) {
        Spacer(Modifier.height(spacing.md))
        Text(
            text = stringResource(R.string.currency_title),
            style = MoaTheme.typography.titleLarge,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(R.string.currency_subtitle),
            style = MoaTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(spacing.md))

        CurrencyConverter(
            amountInput = uiState.amountInput,
            sendCurrency = uiState.sendCurrency,
            receiveCurrency = uiState.receiveCurrency,
            foreignCurrencies = uiState.foreignCurrencies,
            onAmountChange = onAmountChange,
            onForeignCurrencyChange = onForeignCurrencyChange,
            onSwapClick = onSwapClick,
        )

        // "1 KRW = 13.5591 IDR · Updated Nov 24" (market rate, blend of the sources below).
        uiState.marketRate?.let { rate ->
            Spacer(Modifier.height(spacing.sm))
            Text(
                text = stringResource(
                    R.string.currency_market_rate,
                    uiState.sendCurrency.code,
                    rate.formatRate(),
                    uiState.receiveCurrency.code,
                ) + (uiState.exchangeRate?.date?.let { " · " + stringResource(R.string.currency_updated, it.format(UpdatedFormat)) } ?: ""),
                style = MoaTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(spacing.xl))
        MoaSectionHeader(title = stringResource(R.string.currency_sources_title))
        Text(
            text = stringResource(R.string.currency_sources_subtitle),
            style = MoaTheme.typography.caption,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(spacing.md))

        val quotes = uiState.quotes
        when {
            uiState.isLoading && quotes.isEmpty() -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.xxl),
            ) {
                CircularProgressIndicator(color = colors.primary)
            }

            uiState.error != null -> Column {
                ApiErrorText(error = uiState.error)
                MoaSecondaryButton(text = stringResource(R.string.action_retry), onClick = onRetry)
            }

            quotes.isEmpty() -> Text(
                text = stringResource(R.string.currency_empty),
                style = MoaTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )

            else -> Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                quotes.forEach { quote ->
                    ProviderQuoteCard(
                        quote = quote,
                        sendCurrency = uiState.sendCurrency,
                        receiveCurrency = uiState.receiveCurrency,
                    )
                }
            }
        }
        Spacer(Modifier.height(spacing.xl))
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun CurrencyContentPreview() {
    val date = LocalDate.of(2026, 11, 24)
    MoaTheme {
        CurrencyContent(
            uiState = CurrencyUiState(
                isLoading = false,
                exchangeRate = ExchangeRate(
                    currencyCode = "IDR",
                    rate = 13.5591,
                    date = date,
                    sources = listOf(
                        RateSource("BI", "Bank Indonesia", 13.5528, date),
                        RateSource("BDI", "Banca d'Italia", 13.552, date.minusDays(1)),
                    ),
                ),
            ),
            onAmountChange = {},
            onForeignCurrencyChange = {},
            onSwapClick = {},
            onRetry = {},
        )
    }
}
