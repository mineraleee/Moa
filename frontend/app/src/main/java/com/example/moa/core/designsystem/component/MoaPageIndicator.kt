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
import androidx.compose.ui.tooling.preview.Preview
import com.example.moa.core.designsystem.theme.MoaTheme

@Composable
fun MoaPageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val sizes = MoaTheme.sizes

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MoaTheme.spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (selected) sizes.indicatorActiveWidth else sizes.indicatorDot,
                label = "indicatorWidth",
            )
            val color by animateColorAsState(
                targetValue = if (selected) colors.primaryDark else colors.primary,
                label = "indicatorColor",
            )
            Box(
                Modifier
                    .height(sizes.indicatorDot)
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
