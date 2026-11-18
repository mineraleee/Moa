package com.example.moa.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme

/** Temporary placeholder for tabs whose design isn't implemented yet. */
@Composable
fun MoaComingSoon(
    title: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(MoaTheme.spacing.xl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = title, style = MoaTheme.typography.displayLarge, color = MoaTheme.colors.textPrimary)
        Spacer(Modifier.height(MoaTheme.spacing.xs))
        Text(
            text = stringResource(R.string.coming_soon_body),
            style = MoaTheme.typography.bodyMedium,
            color = MoaTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}
