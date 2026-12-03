package com.example.moa.feature.pockets.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PocketsHeader(
    name: String?,
    initial: String,
    monthYearLabel: String,
    monthShortLabel: String,
    /** Months to pick from, newest first. */
    months: List<YearMonth>,
    selectedMonth: YearMonth,
    onMonthSelected: (YearMonth) -> Unit,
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
        MonthPicker(
            label = monthShortLabel,
            months = months,
            selected = selectedMonth,
            onSelect = onMonthSelected,
        )
    }
}

/** "Nov ▾" pill; opens a list of the months that have payments. */
@Composable
private fun MonthPicker(
    label: String,
    months: List<YearMonth>,
    selected: YearMonth,
    onSelect: (YearMonth) -> Unit,
) {
    val colors = MoaTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val monthFormat = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US) }

    Box {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MoaTheme.spacing.xxs),
            modifier = Modifier
                .clip(MoaTheme.shapes.pill)
                .background(colors.primaryLight)
                .clickable { expanded = true }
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
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = colors.surface,
            modifier = Modifier.heightIn(max = 320.dp),
        ) {
            months.forEach { month ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = month.format(monthFormat),
                            style = MoaTheme.typography.bodyMedium,
                            color = colors.textPrimary,
                        )
                    },
                    trailingIcon = if (month == selected) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = colors.statusSafe,
                                modifier = Modifier.size(MoaTheme.sizes.iconSmall),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelect(month)
                    },
                )
            }
        }
    }
}
