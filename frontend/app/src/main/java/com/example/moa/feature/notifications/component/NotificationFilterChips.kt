package com.example.moa.feature.notifications.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.feature.notifications.NotificationFilter

/** All / Budget / Transactions — single select. Selected chip is filled coral, as in the design. */
@Composable
fun NotificationFilterChips(
    selected: NotificationFilter,
    onSelect: (NotificationFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MoaTheme.spacing.sm),
        modifier = modifier.selectableGroup(),
    ) {
        NotificationFilter.entries.forEach { filter ->
            FilterChip(
                text = stringResource(filter.labelRes),
                selected = filter == selected,
                onClick = { onSelect(filter) },
            )
        }
    }
}

private val NotificationFilter.labelRes: Int
    get() = when (this) {
        NotificationFilter.ALL -> R.string.notifications_filter_all
        NotificationFilter.BUDGET -> R.string.notifications_filter_budget
        NotificationFilter.TRANSACTIONS -> R.string.notifications_filter_transactions
    }

@Composable
private fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MoaTheme.colors
    val shape = MoaTheme.shapes.pill
    Text(
        text = text,
        style = MoaTheme.typography.bodyMedium,
        color = if (selected) colors.surface else colors.textPrimary,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) colors.primary else colors.surface)
            .border(1.dp, if (selected) colors.primary else colors.divider, shape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = MoaTheme.spacing.md, vertical = MoaTheme.spacing.xs),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFDF1EE)
@Composable
private fun NotificationFilterChipsPreview() {
    MoaTheme { NotificationFilterChips(selected = NotificationFilter.ALL, onSelect = {}) }
}
