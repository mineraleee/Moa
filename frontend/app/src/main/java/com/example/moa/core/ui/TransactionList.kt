package com.example.moa.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaTag
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Transaction
import com.example.moa.core.util.formatWon

/** Card listing transactions: merchant, category tag, time and amount. */
@Composable
fun TransactionListCard(
    transactions: List<Transaction>,
    modifier: Modifier = Modifier,
    onTransactionClick: (Transaction) -> Unit = {},
) {
    val spacing = MoaTheme.spacing
    MoaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = spacing.lg, vertical = spacing.md),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
            transactions.forEach { transaction ->
                TransactionRow(transaction = transaction)
            }
        }
    }
}

@Composable
fun TransactionRow(
    transaction: Transaction,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = transaction.merchant, style = MoaTheme.typography.titleSmall, color = colors.textPrimary)
            Spacer(Modifier.height(MoaTheme.spacing.xxs))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MoaTag(
                    text = stringResource(transaction.category.labelRes),
                    background = transaction.category.tint,
                )
                Spacer(Modifier.width(MoaTheme.spacing.sm))
                Text(text = transaction.time, style = MoaTheme.typography.caption, color = colors.textSecondary)
            }
        }
        Text(text = transaction.amount.formatWon(), style = MoaTheme.typography.titleMedium, color = colors.textPrimary)
    }
}
