package com.example.moa.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 4dp-based spacing scale. */
@Immutable
data class MoaSpacing(
    val none: Dp = 0.dp,
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 40.dp,
    val huge: Dp = 48.dp,

    /** Horizontal padding of full-width screen content. */
    val screenHorizontal: Dp = 24.dp,
    /** Horizontal padding inside the auth bottom sheet. */
    val sheetHorizontal: Dp = 24.dp,
)

/** Fixed component sizes. */
@Immutable
data class MoaSizes(
    val buttonHeight: Dp = 48.dp,
    val textFieldHeight: Dp = 48.dp,
    val iconSmall: Dp = 18.dp,
    val iconMedium: Dp = 20.dp,
    val indicatorDot: Dp = 7.dp,
    val indicatorActiveWidth: Dp = 28.dp,
    val buttonShadow: Dp = 10.dp,
)

@Immutable
data class MoaShapes(
    val small: Shape = RoundedCornerShape(8.dp),
    val medium: Shape = RoundedCornerShape(14.dp),
    val large: Shape = RoundedCornerShape(24.dp),
    val sheet: Shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    val pill: Shape = CircleShape,
)
