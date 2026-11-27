package com.example.moa.feature.profile.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaAvatar
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaStatStrip
import com.example.moa.core.designsystem.component.StatItem
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.UserProfile

/** Avatar, name, email and the counts from GET /me/profile (pockets · transactions · bank linked). */
@Composable
fun ProfileHeaderCard(
    user: UserProfile,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    MoaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.xl),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            MoaAvatar(initial = user.initial, size = 64.dp, onEditClick = onEditClick)
            Spacer(Modifier.height(spacing.sm))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = user.name, style = MoaTheme.typography.titleLarge, color = colors.textPrimary)
                Spacer(Modifier.width(spacing.sm))
                Text(
                    text = stringResource(R.string.profile_edit),
                    style = MoaTheme.typography.bodySmall.copy(textDecoration = TextDecoration.Underline),
                    color = colors.textSecondary,
                    modifier = Modifier.clickable(onClick = onEditClick),
                )
            }
            Spacer(Modifier.height(spacing.xxs))
            Text(text = user.email, style = MoaTheme.typography.bodyMedium, color = colors.textSecondary)
            Spacer(Modifier.height(spacing.md))
            MoaStatStrip(
                items = listOf(
                    StatItem(user.pocketCount.toString(), stringResource(R.string.profile_stat_pockets)),
                    StatItem(user.transactionCount.toString(), stringResource(R.string.profile_stat_transactions)),
                    StatItem(user.bankAccountCount.toString(), stringResource(R.string.profile_stat_banks)),
                ),
            )
        }
    }
}
