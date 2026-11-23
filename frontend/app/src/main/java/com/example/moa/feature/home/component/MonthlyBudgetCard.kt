package com.example.moa.feature.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaProgressBar
import com.example.moa.core.designsystem.component.MoaStatStrip
import com.example.moa.core.designsystem.component.StatItem
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.util.formatWon
import kotlin.math.roundToInt

@Composable
fun MonthlyBudgetCard(
    monthLabel: String,
    spent: Long,
    budget: Long,
    progress: Float,
    hasBudget: Boolean,
    left: Long,
    dailyAverage: Long,
    daysLeft: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    MoaCard(
        modifier = modifier.fillMaxWidth(),
        elevation = 8.dp,
        contentPadding = PaddingValues(spacing.lg),
    ) {
        Column {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = monthLabel, style = MoaTheme.typography.titleSmall, color = colors.textPrimary)
                Text(
                    text = if (hasBudget) {
                        stringResource(R.string.home_budget_used, (progress * 100).roundToInt())
                    } else {
                        stringResource(R.string.home_budget_not_set)
                    },
                    style = MoaTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            Text(
                text = stringResource(R.string.home_budget_of, spent.formatWon(), budget.formatWon()),
                style = MoaTheme.typography.caption,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(spacing.sm))
            MoaProgressBar(
                progress = progress,
                brush = Brush.horizontalGradient(listOf(colors.primaryLight, colors.primary)),
                height = 12.dp,
            )
            Spacer(Modifier.height(spacing.md))
            MoaStatStrip(
                valueOnTop = false,
                items = listOf(
                    StatItem(left.formatWon(), stringResource(R.string.home_budget_left)),
                    StatItem(dailyAverage.formatWon(), stringResource(R.string.home_budget_daily_average)),
                    StatItem(daysLeft.toString(), stringResource(R.string.home_budget_days_left)),
                ),
            )
        }
    }
}
