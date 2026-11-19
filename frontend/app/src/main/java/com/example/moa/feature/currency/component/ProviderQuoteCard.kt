package com.example.moa.feature.currency.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Currency
import com.example.moa.core.model.RemittanceProviderType
import com.example.moa.core.model.RemittanceQuote
import com.example.moa.core.util.formatGrouped
import com.example.moa.core.util.formatRate
import com.example.moa.core.util.formatWon

/** One provider: logo, name, type and what the receiver gets with its rate & fee. */
@Composable
fun ProviderQuoteCard(
    quote: RemittanceQuote,
    receiveCurrency: Currency,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val provider = quote.provider

    MoaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(spacing.lg),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(provider.logo),
                    contentDescription = provider.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(40.dp),
                )
                Spacer(Modifier.width(spacing.md))
                Column {
                    Text(text = provider.name, style = MoaTheme.typography.titleMedium, color = colors.textPrimary)
                    Text(
                        text = stringResource(
                            when (provider.type) {
                                RemittanceProviderType.BANK -> R.string.currency_type_bank
                                RemittanceProviderType.REMITTANCE_APP -> R.string.currency_type_app
                            }
                        ),
                        style = MoaTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
            Spacer(Modifier.height(spacing.md))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MoaTheme.shapes.medium)
                    .background(colors.backgroundBlush)
                    .padding(horizontal = spacing.md, vertical = spacing.md),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.currency_receiver_gets),
                        style = MoaTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = receiveCurrency.symbol + quote.receiveAmount.formatGrouped(receiveCurrency.decimals),
                        style = MoaTheme.typography.amountMedium,
                        color = colors.textPrimary,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    LabeledValue(label = stringResource(R.string.currency_rate), value = quote.rate.formatRate())
                    LabeledValue(label = stringResource(R.string.currency_fee), value = provider.feeKrw.formatWon())
                }
            }
        }
    }
}

@Composable
private fun LabeledValue(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, style = MoaTheme.typography.bodySmall, color = MoaTheme.colors.textSecondary)
        Box(Modifier.width(MoaTheme.spacing.xxs))
        Text(text = value, style = MoaTheme.typography.titleSmall, color = MoaTheme.colors.textPrimary)
    }
}
