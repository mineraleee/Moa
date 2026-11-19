package com.example.moa.feature.home.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.util.formatWon
import com.example.moa.feature.home.DaySpending

private val ChartHeight = 120.dp
private val BarWidth = 28.dp
private val TooltipSlot = 28.dp

/** "This week" bar chart (Mon–Sun). Tap a past day to show its amount. */
@Composable
fun WeeklySpendingCard(
    week: List<DaySpending>,
    total: Long,
    selectedIndex: Int,
    onDayClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    // Leave headroom above the tallest bar.
    val maxAmount = (week.maxOfOrNull { it.amount } ?: 0L).coerceAtLeast(1L) * 1.15f

    MoaCard(
        modifier = modifier.fillMaxWidth(),
        elevation = 8.dp,
        contentPadding = PaddingValues(spacing.lg),
    ) {
        Column {
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.home_this_week), style = MoaTheme.typography.titleSmall, color = colors.textPrimary)
                    Text(
                        text = stringResource(R.string.home_this_week_subtitle),
                        style = MoaTheme.typography.caption,
                        color = colors.textSecondary,
                    )
                }
                Text(text = total.formatWon(), style = MoaTheme.typography.titleMedium, color = colors.textPrimary)
            }
            Spacer(Modifier.height(spacing.sm))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                week.forEachIndexed { index, day ->
                    DayBar(
                        day = day,
                        fraction = day.amount / maxAmount,
                        isSelected = index == selectedIndex,
                        onClick = { onDayClick(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DayBar(
    day: DaySpending,
    fraction: Float,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val animatedFraction by animateFloatAsState(targetValue = fraction.coerceIn(0f, 1f), label = "bar")
    val barShape = MoaTheme.shapes.pill

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            enabled = !day.isFuture,
            onClick = onClick,
        ),
    ) {
        // Tooltip may be wider than the column, so let it overflow horizontally.
        Box(Modifier.height(TooltipSlot), contentAlignment = Alignment.Center) {
            if (isSelected && !day.isFuture) {
                Text(
                    text = day.amount.formatWon(),
                    style = MoaTheme.typography.caption,
                    color = colors.surface,
                    maxLines = 1,
                    modifier = Modifier
                        .wrapContentWidth(unbounded = true)
                        .clip(barShape)
                        .background(colors.textPrimary)
                        .padding(horizontal = MoaTheme.spacing.xs, vertical = 2.dp),
                )
            }
        }
        Spacer(Modifier.height(MoaTheme.spacing.xxs))
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .width(BarWidth)
                .height(ChartHeight)
                .then(
                    if (day.isFuture) {
                        // Upcoming day: dashed outline only.
                        Modifier.drawBehind {
                            val r = size.width / 2
                            drawRoundRect(
                                color = colors.primaryLight,
                                cornerRadius = CornerRadius(r, r),
                                style = Stroke(
                                    width = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
                                ),
                            )
                        }.clip(barShape).background(colors.backgroundBlush.copy(alpha = 0.5f))
                    } else {
                        Modifier.clip(barShape).background(colors.backgroundBlush)
                    }
                ),
        ) {
            if (!day.isFuture) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(animatedFraction)
                        .clip(barShape)
                        .background(Brush.verticalGradient(listOf(colors.primary, colors.primaryLight))),
                )
            }
        }
        Spacer(Modifier.height(MoaTheme.spacing.xs))
        Text(text = day.label, style = MoaTheme.typography.caption, color = colors.textSecondary)
    }
}
