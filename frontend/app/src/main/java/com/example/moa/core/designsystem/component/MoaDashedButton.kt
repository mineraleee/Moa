package com.example.moa.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme

//used at "connect back acc"
@Composable
fun MoaDashedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val shape = MoaTheme.shapes.large

    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(MoaTheme.sizes.buttonHeight + 4.dp)
            .drawBehind {
                val stroke = 1.dp.toPx()
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    color = colors.primaryLight,
                    style = Stroke(
                        width = stroke,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
                    ),
                )
            }
            .clip(shape)
            .clickable(onClick = onClick),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_plus),
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(MoaTheme.sizes.iconSmall),
        )
        Spacer(Modifier.width(MoaTheme.spacing.xs))
        Text(text = text, style = MoaTheme.typography.bodyMedium, color = colors.textSecondary)
    }
}
