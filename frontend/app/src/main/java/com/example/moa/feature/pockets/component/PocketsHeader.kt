package com.example.moa.feature.pockets.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaAvatar
import com.example.moa.core.designsystem.theme.MoaTheme

@Composable
fun PocketsHeader(
    name: String?,
    initial: String,
    monthYearLabel: String,
    monthShortLabel: String,
    onMonthClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
        MoaAvatar(initial = initial, size = 48.dp)
        Spacer(Modifier.width(MoaTheme.spacing.sm))
        Column(Modifier.weight(1f)) {
            Text(
                text = if (name != null) {
                    stringResource(R.string.pockets_greeting, name)
                } else {
                    stringResource(R.string.home_greeting_anonymous)
                },
                style = MoaTheme.typography.titleLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.pockets_monthly_overview, monthYearLabel),
                style = MoaTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(MoaTheme.spacing.xs))
        MonthPill(label = monthShortLabel, onClick = onMonthClick)
    }
}

/** "Nov ▾" — visual only for now; the month picker comes later. */
@Composable
private fun MonthPill(label: String, onClick: () -> Unit) {
    val colors = MoaTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MoaTheme.spacing.xxs),
        modifier = Modifier
            .clip(MoaTheme.shapes.pill)
            .background(colors.primaryLight)
            .clickable(onClick = onClick)
            .padding(horizontal = MoaTheme.spacing.sm, vertical = MoaTheme.spacing.xxs + 2.dp),
    ) {
        Text(text = label, style = MoaTheme.typography.titleSmall, color = colors.surface)
        Icon(
            painter = painterResource(R.drawable.ic_chevron_down),
            contentDescription = stringResource(R.string.cd_pockets_month_picker),
            tint = colors.surface,
            modifier = Modifier.size(MoaTheme.sizes.iconSmall),
        )
    }
}
