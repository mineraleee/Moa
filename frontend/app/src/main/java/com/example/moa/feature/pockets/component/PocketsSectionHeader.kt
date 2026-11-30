package com.example.moa.feature.pockets.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.moa.core.designsystem.theme.MoaTheme

/** Section title + a count pill. (`MoaSectionHeader` has no badge slot.) */
@Composable
fun PocketsSectionHeader(
    title: String,
    count: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Text(text = title, style = MoaTheme.typography.titleLarge, color = colors.textPrimary)
        Spacer(Modifier.width(MoaTheme.spacing.xs))
        Text(
            text = count.toString(),
            style = MoaTheme.typography.labelSmall,
            color = colors.textPrimary,
            modifier = Modifier
                .clip(MoaTheme.shapes.pill)
                .background(colors.tintSky)
                .padding(horizontal = MoaTheme.spacing.sm, vertical = 2.dp),
        )
    }
}
