package com.example.moa.core.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.example.moa.R
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.PocketCategory

//label for spending category
@get:StringRes
val PocketCategory.labelRes: Int
    get() = when (this) {
        PocketCategory.FOOD -> R.string.category_food
        PocketCategory.TRANSPORT -> R.string.category_transport
        PocketCategory.SHOPPING -> R.string.category_shopping
        PocketCategory.FUN -> R.string.category_fun
        PocketCategory.CAFE -> R.string.category_cafe
        PocketCategory.OTHERS -> R.string.category_others
    }

//Card header illustration (asset path, see `assets/pockets`)
val PocketCategory.illustration: String
    get() = when (this) {
        PocketCategory.FOOD -> "pockets/food.svg"
        PocketCategory.TRANSPORT -> "pockets/transport.svg"
        PocketCategory.SHOPPING -> "pockets/shopping.svg"
        PocketCategory.FUN -> "pockets/fun.svg"
        PocketCategory.CAFE -> "pockets/cafe.svg"
        PocketCategory.OTHERS -> "pockets/others.svg"
    }

const val POCKET_ILLUSTRATION_RATIO = 165f / 104f

val PocketCategory.tint: Color
    @Composable @ReadOnlyComposable
    get() = when (this) {
        PocketCategory.FOOD -> MoaTheme.colors.tintMint
        PocketCategory.TRANSPORT -> MoaTheme.colors.tintSky
        PocketCategory.SHOPPING -> MoaTheme.colors.tintRose
        PocketCategory.FUN, PocketCategory.CAFE -> MoaTheme.colors.tintPeach
        PocketCategory.OTHERS -> MoaTheme.colors.backgroundBlush
    }

//Budget status colour
@Composable
@ReadOnlyComposable
fun budgetStatusColor(progress: Float): Color = when {
    progress >= 1f -> MoaTheme.colors.statusOverLimit
    progress >= 0.8f -> MoaTheme.colors.statusAlmostFull
    else -> MoaTheme.colors.statusSafe
}
