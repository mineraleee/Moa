package com.example.moa.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme

@Composable
fun MoaBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.action_back),
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = MoaTheme.spacing.sm, vertical = MoaTheme.spacing.xs),
        colors = ButtonDefaults.textButtonColors(contentColor = MoaTheme.colors.textPrimary),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_chevron_left),
            contentDescription = null,
            modifier = Modifier.size(MoaTheme.sizes.iconMedium),
        )
        Spacer(Modifier.width(MoaTheme.spacing.sm))
        Text(text = text, style = MoaTheme.typography.button)
    }
}