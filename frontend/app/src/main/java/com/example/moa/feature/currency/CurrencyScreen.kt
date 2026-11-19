package com.example.moa.feature.currency

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaFilterChip
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Currency
import com.example.moa.feature.currency.component.CurrencyConverter
import com.example.moa.feature.currency.component.ProviderQuoteCard

@Composable
fun CurrencyScreen(viewModel: CurrencyViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CurrencyContent(
        uiState = uiState,
        onAmountChange = viewModel::onAmountChange,
        onForeignCurrencyChange = viewModel::onForeignCurrencyChange,
        onSwapClick = viewModel::onSwapClick,
        onFilterChange = viewModel::onFilterChange,
    )
}

@Composable
fun CurrencyContent(
    uiState: CurrencyUiState,
    onAmountChange: (String) -> Unit,
    onForeignCurrencyChange: (Currency) -> Unit,
    onSwapClick: () -> Unit,
    onFilterChange: (ProviderFilter) -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val quotes = uiState.quotes

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.backgroundBlush)
            .imePadding()
            .verticalScroll(rememberScrollState())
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

        Spacer(Modifier.height(spacing.md))
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            ProviderFilter.entries.forEach { filter ->
                MoaFilterChip(
                    text = stringResource(
                        when (filter) {
                            ProviderFilter.ALL -> R.string.currency_filter_all
                            ProviderFilter.REMITTANCE_APPS -> R.string.currency_filter_apps
                            ProviderFilter.BANKS -> R.string.currency_filter_banks
                        }
                    ),
                    selected = filter == uiState.filter,
                    onClick = { onFilterChange(filter) },
                )
            }
        }

        Spacer(Modifier.height(spacing.md))
        Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
            if (quotes.isEmpty()) {
                Text(
                    text = stringResource(R.string.currency_empty),
                    style = MoaTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            quotes.forEach { quote ->
                ProviderQuoteCard(quote = quote, receiveCurrency = uiState.receiveCurrency)
            }
        }
        Spacer(Modifier.height(spacing.xl))
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun CurrencyContentPreview() {
    MoaTheme {
        CurrencyContent(
            uiState = MockCurrencyState,
            onAmountChange = {},
            onForeignCurrencyChange = {},
            onSwapClick = {},
            onFilterChange = {},
        )
    }
}
