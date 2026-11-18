package com.example.moa.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moa.core.designsystem.theme.MoaTheme

//Primary Button
@Composable
fun MoaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    val colors = MoaTheme.colors
    val shape = MoaTheme.shapes.pill

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.textOnPrimary,
            disabledContainerColor = colors.primaryLight,
            disabledContentColor = colors.textOnPrimary.copy(alpha = 0.6f),
        ),
        elevation = null,
        modifier = modifier
            .fillMaxWidth()
            .height(MoaTheme.sizes.buttonHeight)
            .shadow(
                elevation = if (enabled) MoaTheme.sizes.buttonShadow else 0.dp,
                shape = shape,
                ambientColor = colors.primary,
                spotColor = colors.primary,
            ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = colors.textOnPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(MoaTheme.sizes.iconMedium),
                )
            } else {
                Text(text = text, style = MoaTheme.typography.button)
            }
        }
    }
}

//Secondary button
@Composable
fun MoaSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MoaTheme.colors
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = MoaTheme.shapes.pill,
        border = BorderStroke(1.5.dp, colors.primaryLight),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.surface,
            contentColor = colors.textPrimary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(MoaTheme.sizes.buttonHeight),
    ) {
        Text(text = text, style = MoaTheme.typography.button)
    }
}

@Preview(showBackground = true)
@Composable
private fun MoaButtonPreview() {
    MoaTheme {
        Column(Modifier.padding(24.dp)) {
            MoaPrimaryButton(text = "Create account", onClick = {})
            Box(Modifier.height(12.dp))
            MoaSecondaryButton(text = "Log in", onClick = {})
        }
    }
}
