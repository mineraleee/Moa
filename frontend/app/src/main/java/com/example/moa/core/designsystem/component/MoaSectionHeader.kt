package com.example.moa.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import com.example.moa.core.designsystem.theme.MoaTheme

// Section title with an optional underlined action on the right ("See all", "Add card").
@Composable
fun MoaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: () -> Unit = {},
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(text = title, style = MoaTheme.typography.titleMedium, color = MoaTheme.colors.textPrimary)
        if (actionText != null) {
            Text(
                text = actionText,
                style = MoaTheme.typography.bodySmall.copy(textDecoration = TextDecoration.Underline),
                color = MoaTheme.colors.textSecondary,
                modifier = Modifier.clickable(onClick = onActionClick),
            )
        }
    }
}
