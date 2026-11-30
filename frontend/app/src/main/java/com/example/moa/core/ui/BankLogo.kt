package com.example.moa.core.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme

/** Bundled logo for a bank code */
@DrawableRes
fun bankLogoRes(bankCode: String): Int? = when (bankCode) {
    "081" -> R.drawable.img_bank_hana
    else -> null
}

/** Bank logo; banks without a bundled logo get a tinted circle with a card icon. (maybe soon can update the all the logo) */
@Composable
fun BankLogo(
    bankCode: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    val logo = bankLogoRes(bankCode)
    if (logo != null) {
        Image(
            painter = painterResource(logo),
            contentDescription = contentDescription,
            modifier = modifier.size(size),
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(MoaTheme.colors.tintSky),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_credit_card),
                contentDescription = contentDescription,
                tint = MoaTheme.colors.textSecondary,
                modifier = Modifier.size(size * 0.55f),
            )
        }
    }
}
