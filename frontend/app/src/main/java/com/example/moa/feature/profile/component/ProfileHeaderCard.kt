package com.example.moa.feature.profile.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.UserProfile

@Composable
fun ProfileHeaderCard(
    user: UserProfile,
    bankCount: Int,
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
            ProfileAvatar(initial = user.initial, onEditClick = onEditClick)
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
            ProfileStats(
                pockets = user.pocketCount,
                transactions = user.transactionCount,
                banks = bankCount,
            )
        }
    }
}

@Composable
private fun ProfileAvatar(initial: String, onEditClick: () -> Unit) {
    val colors = MoaTheme.colors
    Box(Modifier.size(72.dp)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.Center)
                .clip(CircleShape)
                .background(colors.surface)
                .border(1.5.dp, colors.primaryDark, CircleShape),
        ) {
            Text(
                text = initial,
                fontFamily = FontFamily.Cursive,
                fontSize = 34.sp,
                color = colors.textPrimary,
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 2.dp, y = (-2).dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(colors.tintPeach)
                .clickable(onClick = onEditClick),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_pencil),
                contentDescription = stringResource(R.string.cd_edit_photo),
                tint = colors.primaryDark,
                modifier = Modifier.size(13.dp),
            )
        }
    }
}

@Composable
private fun ProfileStats(pockets: Int, transactions: Int, banks: Int) {
    val colors = MoaTheme.colors
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(MoaTheme.shapes.medium)
            .background(colors.backgroundBlush)
            .padding(vertical = MoaTheme.spacing.sm),
    ) {
        StatItem(value = pockets, label = stringResource(R.string.profile_stat_pockets), Modifier.weight(1f))
        StatDivider()
        StatItem(value = transactions, label = stringResource(R.string.profile_stat_transactions), Modifier.weight(1f))
        StatDivider()
        StatItem(value = banks, label = stringResource(R.string.profile_stat_banks), Modifier.weight(1f))
    }
}

@Composable
private fun StatDivider() {
    VerticalDivider(
        thickness = 1.dp,
        color = MoaTheme.colors.primaryLight,
        modifier = Modifier
            .fillMaxHeight()
            .padding(vertical = MoaTheme.spacing.xxs),
    )
}

@Composable
private fun StatItem(value: Int, label: String, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(text = value.toString(), style = MoaTheme.typography.amountMedium, color = MoaTheme.colors.textPrimary)
        Text(text = label, style = MoaTheme.typography.bodySmall, color = MoaTheme.colors.textPrimary)
    }
}
