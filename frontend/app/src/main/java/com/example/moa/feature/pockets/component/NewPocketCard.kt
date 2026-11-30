package com.example.moa.feature.pockets.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.theme.MoaTheme

/** Last grid slot: "+ New Pocket". The caller sets its size (see `PocketGrid`). */
@Composable
fun NewPocketCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    MoaCard(
        modifier = modifier,
        onClick = onClick,
        elevation = 8.dp,
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .background(colors.tintRose),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(colors.primary),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_plus),
                    contentDescription = null,
                    tint = colors.surface,
                    modifier = Modifier.size(MoaTheme.sizes.iconMedium + 4.dp),
                )
            }
            Spacer(Modifier.height(MoaTheme.spacing.sm))
            Text(
                text = stringResource(R.string.pockets_new_pocket),
                style = MoaTheme.typography.titleMedium,
                color = colors.textSecondary,
            )
        }
    }
}
