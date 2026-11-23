package com.example.moa.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaTag
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.Transaction
import com.example.moa.core.util.formatShort
import com.example.moa.core.util.formatWon

/**
 * Card listing transactions: merchant, pocket tag, time and amount.
 * [pockets] resolves each transaction's pocket name/colour.
 */
@Composable
fun TransactionListCard(
    transactions: List<Transaction>,
    pockets: Map<String, Pocket>,
    modifier: Modifier = Modifier,
    onTransactionClick: ((Transaction) -> Unit)? = null,
) {
    val spacing = MoaTheme.spacing
    MoaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = spacing.xs),
    ) {
        Column {
            transactions.forEach { transaction ->
                TransactionRow(
                    transaction = transaction,
                    pocket = transaction.pocketId?.let(pockets::get),
                    modifier = Modifier
                        .then(
                            if (onTransactionClick != null) {
                                Modifier.clickable { onTransactionClick(transaction) }
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = spacing.lg, vertical = spacing.sm),
                )
            }
        }
    }
}

@Composable
fun TransactionRow(
    transaction: Transaction,
    pocket: Pocket?,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = transaction.merchant,
                style = MoaTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(MoaTheme.spacing.xxs))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MoaTag(
                    text = pocket?.name ?: stringResource(R.string.home_uncategorized),
                    background = pocket?.category?.tint ?: colors.divider,
                )
                transaction.approvedAt?.let { approvedAt ->
                    Spacer(Modifier.width(MoaTheme.spacing.sm))
                    Text(text = approvedAt.formatShort(), style = MoaTheme.typography.caption, color = colors.textSecondary)
                }
            }
        }
        Spacer(Modifier.width(MoaTheme.spacing.sm))
        Text(text = transaction.amount.formatWon(), style = MoaTheme.typography.titleMedium, color = colors.textPrimary)
    }
}
