package com.example.moa.feature.pockets.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaProgressBar
import com.example.moa.core.designsystem.component.MoaSvgImage
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Pocket
import com.example.moa.core.ui.POCKET_ILLUSTRATION_RATIO
import com.example.moa.core.ui.budgetStatusColor
import com.example.moa.core.ui.illustration
import com.example.moa.core.util.formatGrouped
import com.example.moa.core.util.formatWon

/**
 * Pocket card for the Pockets tab: like the shared `PocketCard`, plus a status badge
 * (Safe / 84% / Over) and a "left / over" + percent footer.
 *
 * [shareOfMonth] non-null → a past month: only what was spent and its share of that month.
 * No budget, badge or progress bar, because a pocket only stores today's budget.
 */
@Composable
fun PocketOverviewCard(
    pocket: Pocket,
    modifier: Modifier = Modifier,
    shareOfMonth: Int? = null,
    onClick: (() -> Unit)? = null,
) {
    val showBudget = shareOfMonth == null
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val progress = pocket.progress
    val percent = (progress * 100).toInt()
    val statusColor = if (pocket.hasBudget) budgetStatusColor(progress) else colors.textSecondary

    MoaCard(
        modifier = modifier,
        onClick = onClick,
        elevation = 8.dp,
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
            Column(Modifier.padding(start = spacing.md, end = spacing.md, bottom = spacing.md)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = pocket.name,
                        style = MoaTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (showBudget && pocket.hasBudget) {
                        StatusBadge(
                            text = pocketStatusLabel(progress),
                            color = statusColor,
                            modifier = Modifier.padding(start = spacing.xs),
                        )
                    }
                }
                Spacer(Modifier.height(spacing.xxs))
                Text(
                    text = pocket.spent.formatWon(),
                    style = MoaTheme.typography.amountMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                )
                Text(
                    text = when {
                        shareOfMonth != null -> stringResource(R.string.pockets_share_of_month, shareOfMonth)
                        pocket.hasBudget -> "/" + pocket.budget.formatWon()
                        else -> stringResource(R.string.pockets_budget_not_set)
                    },
                    style = MoaTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                // Past month: no budget → no progress bar or left/over footer.
                if (showBudget) {
                    Spacer(Modifier.height(spacing.sm))
                    MoaProgressBar(progress = progress, color = statusColor, trackColor = colors.divider)
                    Spacer(Modifier.height(spacing.xs))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (pocket.hasBudget) {
                            Text(
                                text = if (progress >= 1f) {
                                    stringResource(R.string.pockets_over_by, (pocket.spent - pocket.budget).formatCompactWon())
                                } else {
                                    stringResource(R.string.pockets_left, (pocket.budget - pocket.spent).formatCompactWon())
                                },
                                style = MoaTheme.typography.labelSmall,
                                color = statusColor,
                            )
                            Text(
                                text = stringResource(R.string.pockets_percent, percent),
                                style = MoaTheme.typography.labelSmall,
                                color = colors.textPrimary,
                            )
                        } else {
                            // Invisible placeholder: reserves one labelSmall line so every card is the same height.
                            // Hidden from screen readers too.
                            Text(
                                text = "0",
                                style = MoaTheme.typography.labelSmall,
                                color = Color.Transparent,
                                modifier = Modifier.clearAndSetSemantics {},
                            )
                        }
                    }
                }
            }
        }
    }
}

/** "Safe" below 80%, the percent from 80%, "Over" from 100%. */
@Composable
internal fun pocketStatusLabel(progress: Float): String = when {
    progress >= 1f -> stringResource(R.string.pockets_status_over)
    progress >= 0.8f -> stringResource(R.string.pockets_status_percent, (progress * 100).toInt())
    else -> stringResource(R.string.pockets_status_safe)
}

@Composable
internal fun StatusBadge(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MoaTheme.typography.caption,
        color = color,
        maxLines = 1,
        modifier = modifier
            .clip(MoaTheme.shapes.pill)
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = MoaTheme.spacing.sm, vertical = 2.dp),
    )
}

/** 80000 → "₩80k", 950 → "₩950". */
private fun Long.formatCompactWon(): String =
    if (this >= 1_000) "₩" + (this / 1_000).formatGrouped() + "k" else formatWon()
