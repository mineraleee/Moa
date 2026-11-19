package com.example.moa.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moa.core.designsystem.theme.MoaTheme

data class StatItem(val value: String, val label: String)

//stats,part of information about left, daily avg, n days left
@Composable
fun MoaStatStrip(
    items: List<StatItem>,
    modifier: Modifier = Modifier,
    valueOnTop: Boolean = true,
) {
    val colors = MoaTheme.colors
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(MoaTheme.shapes.medium)
            .background(colors.backgroundBlush)
            .padding(vertical = MoaTheme.spacing.sm),
    ) {
        items.forEachIndexed { index, item ->
            if (index > 0) {
                VerticalDivider(
                    thickness = 1.dp,
                    color = colors.primaryLight,
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(vertical = MoaTheme.spacing.xxs),
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
            ) {
                val value: @Composable () -> Unit = {
                    Text(
                        text = item.value,
                        style = if (valueOnTop) MoaTheme.typography.amountMedium else MoaTheme.typography.titleSmall,
                        color = colors.textPrimary,
                    )
                }
                val label: @Composable () -> Unit = {
                    Text(text = item.label, style = MoaTheme.typography.bodySmall, color = colors.textPrimary)
                }
                if (valueOnTop) { value(); label() } else { label(); value() }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MoaStatStripPreview() {
    MoaTheme {
        MoaStatStrip(
            items = listOf(StatItem("₩552,000", "Left"), StatItem("₩89,000", "Daily Average"), StatItem("16", "Days Left")),
            valueOnTop = false,
        )
    }
}
