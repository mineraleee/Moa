package com.example.moa.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.moa.core.designsystem.theme.MoaTheme

@Composable
fun MoaFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    Text(
        text = text,
        style = MoaTheme.typography.bodyMedium,
        color = if (selected) colors.surface else colors.textPrimary,
        modifier = modifier
            .clip(MoaTheme.shapes.pill)
            .background(if (selected) colors.textPrimary else colors.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = MoaTheme.spacing.md, vertical = MoaTheme.spacing.xs),
    )
}

// Transaction category
@Composable
fun MoaTag(
    text: String,
    background: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MoaTheme.typography.caption,
        color = MoaTheme.colors.textPrimary,
        modifier = modifier
            .clip(MoaTheme.shapes.small)
            .background(background)
            .padding(horizontal = MoaTheme.spacing.xs, vertical = 2.dp),
    )
}
