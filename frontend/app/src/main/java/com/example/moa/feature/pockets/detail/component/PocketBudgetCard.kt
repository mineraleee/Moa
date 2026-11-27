package com.example.moa.feature.pockets.detail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.component.MoaProgressBar
import com.example.moa.core.designsystem.component.MoaSvgImage
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Pocket
import com.example.moa.core.ui.POCKET_ILLUSTRATION_RATIO
import com.example.moa.core.ui.budgetStatusColor
import com.example.moa.core.ui.illustration
import com.example.moa.core.util.formatWon
import com.example.moa.feature.pockets.component.StatusBadge
import com.example.moa.feature.pockets.component.pocketStatusLabel

/** Illustration, spent / budget, status-coloured progress and the "Edit Budget" button. */
@Composable
fun PocketBudgetCard(
    pocket: Pocket,
    onEditBudgetClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val progress = pocket.progress
    val statusColor = if (pocket.hasBudget) budgetStatusColor(progress) else colors.textSecondary
    val over = pocket.spent - pocket.budget

    MoaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column {
            MoaSvgImage(
                assetPath = pocket.category.illustration,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(POCKET_ILLUSTRATION_RATIO),
            )
            Column(Modifier.padding(start = spacing.lg, end = spacing.lg, bottom = spacing.lg)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.pockets_spent_label),
                        style = MoaTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                    if (pocket.hasBudget) {
                        StatusBadge(text = pocketStatusLabel(progress), color = statusColor)
                    }
                }
                Spacer(Modifier.height(spacing.xxs))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = pocket.spent.formatWon(),
                        style = MoaTheme.typography.amountLarge.copy(fontSize = 32.sp, lineHeight = 40.sp),
                        color = colors.textPrimary,
                    )
                    Spacer(Modifier.width(spacing.xs))
                    Text(
                        text = if (pocket.hasBudget) {
                            "/ " + pocket.budget.formatWon()
                        } else {
                            stringResource(R.string.pockets_budget_not_set)
                        },
                        style = MoaTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Spacer(Modifier.height(spacing.sm))
                MoaProgressBar(progress = progress, color = statusColor, trackColor = colors.divider, height = 10.dp)
                if (pocket.hasBudget) {
                    Spacer(Modifier.height(spacing.sm))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (over > 0) {
                                stringResource(R.string.pockets_over_budget, over.formatWon())
                            } else {
                                stringResource(R.string.pockets_left, (-over).formatWon())
                            },
                            style = MoaTheme.typography.bodySmall,
                            color = if (over > 0) statusColor else colors.textSecondary,
                        )
                        Text(
                            text = stringResource(R.string.pockets_percent_used, (progress * 100).toInt()),
                            style = MoaTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
                Spacer(Modifier.height(spacing.lg))
                MoaPrimaryButton(
                    text = stringResource(
                        if (pocket.hasBudget) R.string.pockets_edit_budget else R.string.pockets_set_budget,
                    ),
                    onClick = onEditBudgetClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
