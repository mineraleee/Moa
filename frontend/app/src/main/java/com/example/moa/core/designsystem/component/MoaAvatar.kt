package com.example.moa.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme

@Composable
fun MoaAvatar(
    initial: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    onEditClick: (() -> Unit)? = null,
) {
    val colors = MoaTheme.colors
    val badgeSize = size * 0.36f

    Box(modifier.size(size + if (onEditClick != null) badgeSize / 3 else 0.dp)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .align(Alignment.Center)
                .clip(CircleShape)
                .background(colors.surface)
                .border(1.5.dp, colors.primaryDark, CircleShape),
        ) {
            Text(
                text = initial,
                fontFamily = FontFamily.Cursive,
                fontSize = (size.value * 0.52f).sp,
                color = colors.textPrimary,
            )
        }
        if (onEditClick != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(colors.tintPeach)
                    .clickable(onClick = onEditClick),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_pencil),
                    contentDescription = stringResource(R.string.cd_edit_photo),
                    tint = colors.primaryDark,
                    modifier = Modifier.size(badgeSize * 0.55f),
                )
            }
        }
    }
}
