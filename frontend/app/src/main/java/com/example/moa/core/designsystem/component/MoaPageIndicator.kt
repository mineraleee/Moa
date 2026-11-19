package com.example.moa.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.moa.core.designsystem.theme.MoaTheme

@Composable
fun MoaPageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
    activeColor: Color = MoaTheme.colors.primaryDark,
    inactiveColor: Color = MoaTheme.colors.primary,
    dotSize: Dp = MoaTheme.sizes.indicatorDot,
    activeWidth: Dp = MoaTheme.sizes.indicatorActiveWidth,
    spacing: Dp = MoaTheme.spacing.lg,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (selected) activeWidth else dotSize,
                label = "indicatorWidth",
            )
            val color by animateColorAsState(
                targetValue = if (selected) activeColor else inactiveColor,
                label = "indicatorColor",
            )
            Box(
                Modifier
                    .height(dotSize)
                    .width(width)
                    .clip(MoaTheme.shapes.pill)
                    .background(color)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MoaPageIndicatorPreview() {
    MoaTheme { MoaPageIndicator(pageCount = 3, currentPage = 0) }
}

@Preview(showBackground = true)
@Composable
private fun MoaPageIndicatorSmallPreview() {
    MoaTheme {
        MoaPageIndicator(
            pageCount = 3,
            currentPage = 0,
            activeColor = MoaTheme.colors.primary,
            inactiveColor = MoaTheme.colors.divider,
            dotSize = 6.dp,
            activeWidth = 24.dp,
            spacing = 4.dp,
        )
    }
}
