package com.example.moa.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaProgressBar
import com.example.moa.core.designsystem.component.MoaSvgImage
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Pocket
import com.example.moa.core.util.formatWon

//Pocket summary: illustrated header, spent / budget and a status-coloured progress bar.
@Composable
fun PocketCard(
    pocket: Pocket,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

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
                Text(text = pocket.name, style = MoaTheme.typography.titleSmall, color = colors.textSecondary)
                Spacer(Modifier.height(spacing.xxs))
                Text(text = pocket.spent.formatWon(), style = MoaTheme.typography.titleMedium, color = colors.textPrimary)
                Text(
                    text = if (pocket.hasBudget) {
                        "/" + pocket.budget.formatWon()
                    } else {
                        stringResource(R.string.pocket_no_budget)
                    },
                    style = MoaTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(spacing.sm))
                MoaProgressBar(
                    progress = pocket.progress,
                    color = budgetStatusColor(pocket.progress),
                    trackColor = colors.divider,
                )
            }
        }
    }
}
