package com.example.moa.feature.currency.component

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaTag
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Currency
import com.example.moa.core.util.formatMoney
import com.example.moa.core.util.formatRate
import com.example.moa.feature.currency.RateQuote
import java.time.format.DateTimeFormatter
import java.util.Locale

private val UpdatedFormat = DateTimeFormatter.ofPattern("MMM d", Locale.US)

/** One official rate source: who publishes it, what the receiver gets with it, the rate and its date. */
@Composable
fun ProviderQuoteCard(
    quote: RateQuote,
    sendCurrency: Currency,
    receiveCurrency: Currency,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val source = quote.source

    MoaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(spacing.lg),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SourceBadge(code = source.code)
                Spacer(Modifier.width(spacing.md))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = source.name,
                        style = MoaTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    source.date?.let { date ->
                        Text(
                            text = stringResource(R.string.currency_updated, date.format(UpdatedFormat)),
                            style = MoaTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
                if (quote.isBest) {
                    Spacer(Modifier.width(spacing.xs))
                    MoaTag(text = stringResource(R.string.currency_best_rate), background = colors.tintMint)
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
                    .padding(spacing.md),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.currency_receiver_gets),
                        style = MoaTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = quote.receiveAmount.formatMoney(receiveCurrency),
                        style = MoaTheme.typography.amountMedium,
                        color = colors.textPrimary,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.currency_rate),
                        style = MoaTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = stringResource(
                            R.string.currency_rate_value,
                            sendCurrency.code,
                            quote.rate.formatRate(),
                            receiveCurrency.code,
                        ),
                        style = MoaTheme.typography.titleSmall,
                        color = colors.textPrimary,
                    )
                }
            }
        }
    }
}

/** Round badge with the source's short code ("BI", "ECB") — sources have no logos. */
@Composable
private fun SourceBadge(code: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MoaTheme.colors.tintSky),
    ) {
        Text(
            text = code.take(4),
            style = MoaTheme.typography.labelSmall,
            color = MoaTheme.colors.textPrimary,
            maxLines = 1,
        )
    }
}
