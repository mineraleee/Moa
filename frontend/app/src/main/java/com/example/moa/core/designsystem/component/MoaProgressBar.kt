package com.example.moa.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.moa.core.designsystem.theme.MoaTheme

@Composable
fun MoaProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MoaTheme.colors.primary,
    brush: Brush = SolidColor(color),
    trackColor: Color = MoaTheme.colors.backgroundBlush,
    height: Dp = 6.dp,
) {
    val animated by animateFloatAsState(targetValue = progress.coerceIn(0f, 1f), label = "progress")
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(MoaTheme.shapes.pill)
            .background(trackColor),
    ) {
        Box(
            Modifier
                .fillMaxWidth(animated)
                .fillMaxHeight()
                .clip(MoaTheme.shapes.pill)
                .background(brush),
        )
    }
}
