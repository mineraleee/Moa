package com.example.moa.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.moa.core.designsystem.theme.MoaTheme

//White rounded card w soft shadow
@Composable
fun MoaCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = MoaTheme.shapes.large,
    elevation: Dp = 12.dp,
    border: BorderStroke? = null,
    contentPadding: PaddingValues = PaddingValues(MoaTheme.spacing.md),
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = MoaTheme.colors
    val cardModifier = modifier.shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = colors.textPrimary.copy(alpha = 0.25f),
        spotColor = colors.textPrimary.copy(alpha = 0.25f),
    )
    val inner: @Composable () -> Unit = {
        Box(Modifier.padding(contentPadding), content = content)
    }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = cardModifier, shape = shape, color = colors.surface, border = border, content = inner)
    } else {
        Surface(modifier = cardModifier, shape = shape, color = colors.surface, border = border, content = inner)
    }
}
