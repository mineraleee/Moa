package com.example.moa.feature.pockets.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaProgressBar
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.util.formatWon

/** "Total Pocket Spent" card: month totals, progress bar and the Set Budget / Add Pocket actions. */
@Composable
fun PocketsSummaryCard(
    spent: Long,
    budget: Long,
    percentUsed: Int,
    progress: Float,
    remaining: Long,
    overBy: Long,
    onSetBudgetClick: () -> Unit,
    onAddPocketClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val hasBudget = budget > 0

    MoaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(spacing.lg),
    ) {
        Column {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.pockets_total_spent),
                    style = MoaTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
                if (hasBudget) {
                    Text(
                        text = stringResource(R.string.pockets_percent_used, percentUsed),
                        style = MoaTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }
            Spacer(Modifier.height(spacing.xxs))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = spent.formatWon(),
                    style = MoaTheme.typography.amountLarge.copy(fontSize = 32.sp, lineHeight = 40.sp),
                    color = colors.textPrimary,
                )
                Spacer(Modifier.width(spacing.xs))
                Text(
                    text = if (hasBudget) "/ " + budget.formatWon() else stringResource(R.string.pockets_budget_not_set),
                    style = MoaTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            Spacer(Modifier.height(spacing.sm))
            MoaProgressBar(
                progress = progress,
                brush = Brush.horizontalGradient(listOf(colors.primaryLight, colors.primary)),
                height = 10.dp,
            )
            if (hasBudget) {
                Spacer(Modifier.height(spacing.sm))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (overBy > 0) {
                            stringResource(R.string.pockets_over_budget, overBy.formatWon())
                        } else {
                            stringResource(R.string.pockets_remaining, remaining.formatWon())
                        },
                        style = MoaTheme.typography.bodySmall,
                        color = if (overBy > 0) colors.statusOverLimit else colors.textSecondary,
                    )
                    Text(
                        text = stringResource(R.string.pockets_total_budget, budget.formatWon()),
                        style = MoaTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
            Spacer(Modifier.height(spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                SummaryActionButton(
                    text = stringResource(R.string.pockets_set_budget),
                    iconRes = R.drawable.ic_credit_card,
                    onClick = onSetBudgetClick,
                    modifier = Modifier.weight(1f),
                )
                SummaryActionButton(
                    text = stringResource(R.string.pockets_add_pocket),
                    iconRes = R.drawable.ic_plus,
                    onClick = onAddPocketClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Summary for a past month: only what was spent. No budget, progress bar or actions, because a
 * pocket only stores today's budget.
 */
@Composable
fun PastMonthSummaryCard(
    spent: Long,
    monthLabel: String,
    paymentCount: Int,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    MoaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(spacing.lg),
    ) {
        Column {
            Text(
                text = stringResource(R.string.pockets_total_spent_in, monthLabel),
                style = MoaTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(spacing.xxs))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    // "—" while the month loads, so the old month's total never shows under the new label.
                    text = if (isLoading) "—" else spent.formatWon(),
                    style = MoaTheme.typography.amountLarge.copy(fontSize = 32.sp, lineHeight = 40.sp),
                    color = colors.textPrimary,
                )
                if (!isLoading) {
                    Spacer(Modifier.width(spacing.xs))
                    Text(
                        text = pluralStringResource(R.plurals.pockets_payment_count, paymentCount, paymentCount),
                        style = MoaTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
            }
            Spacer(Modifier.height(spacing.sm))
            Text(
                text = stringResource(R.string.pockets_past_month_note),
                style = MoaTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun SummaryActionButton(
    text: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(MoaTheme.shapes.pill)
            .background(colors.tintPeach)
            .clickable(onClick = onClick)
            .padding(horizontal = MoaTheme.spacing.sm, vertical = MoaTheme.spacing.sm),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = colors.textPrimary,
            modifier = Modifier.size(MoaTheme.sizes.iconSmall),
        )
        Spacer(Modifier.width(MoaTheme.spacing.xs))
        Text(text = text, style = MoaTheme.typography.titleSmall, color = colors.textPrimary, maxLines = 1)
    }
}
