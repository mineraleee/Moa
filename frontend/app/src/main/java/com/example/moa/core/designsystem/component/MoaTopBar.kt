package com.example.moa.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme

//back icon + title n subtitle
@Composable
fun MoaTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val spacing = MoaTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = spacing.xs, end = spacing.xl, top = spacing.md),
        verticalAlignment = Alignment.Top,
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_left),
                contentDescription = stringResource(R.string.action_back),
                tint = MoaTheme.colors.textPrimary,
                modifier = Modifier.size(MoaTheme.sizes.iconMedium + 2.dp),
            )
        }
        Column(Modifier.padding(top = spacing.xs)) {
            Text(text = title, style = MoaTheme.typography.titleLarge, color = MoaTheme.colors.textPrimary)
            if (subtitle != null) {
                Text(text = subtitle, style = MoaTheme.typography.bodySmall, color = MoaTheme.colors.textSecondary)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MoaTopBarPreview() {
    MoaTheme {
        MoaTopBar(
            title = "Connect Your Bank",
            subtitle = "Enter your bank account name and password",
            onBackClick = {},
        )
    }
}
