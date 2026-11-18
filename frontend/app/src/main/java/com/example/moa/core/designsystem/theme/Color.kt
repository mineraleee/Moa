package com.example.moa.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
internal object MoaPalette {
    // Primary & Secondary
    val Coral = Color(0xFFEE8672)
    val CoralLight = Color(0xFFF4A08C)
    val CoralDark = Color(0xFFD9614B)
    val SoftBlue = Color(0xFF8FB8E8)
    val SageTeal = Color(0xFF8DBDB8)

    // Neutral
    val Blush = Color(0xFFFDF1EE)
    val White = Color(0xFFFFFFFF)
    val Charcoal = Color(0xFF2A2D3A)

    // Icon tints
    val Mint = Color(0xFFDDF3EA)
    val Peach = Color(0xFFFFE7D1)
    val Rose = Color(0xFFFBE3E8)
    val Sky = Color(0xFFDDEFFA)

    // Budget status
    val Safe = Color(0xFF2FA66A)
    val AlmostFull = Color(0xFFF5A623)
    val OverLimit = Color(0xFFD93B3B)

    // Supporting greys (derived from Charcoal, used for secondary text & outlines in the mockups)
    val Slate = Color(0xFF5C6070)
    val Grey = Color(0xFF8E92A0)
    val GreyLight = Color(0xFFE8E9ED)
}

/** Semantic color tokens consumed by the UI. */
@Immutable
data class MoaColors(
    val primary: Color,
    val primaryLight: Color,
    val primaryDark: Color,
    val secondary: Color,
    val tertiary: Color,

    val background: Color,
    val backgroundBlush: Color,
    val surface: Color,

    val textPrimary: Color,
    val textSecondary: Color,
    val textHint: Color,
    val textOnPrimary: Color,
    val textLink: Color,

    val border: Color,
    val borderFocused: Color,
    val divider: Color,

    val tintMint: Color,
    val tintPeach: Color,
    val tintRose: Color,
    val tintSky: Color,

    val statusSafe: Color,
    val statusAlmostFull: Color,
    val statusOverLimit: Color,
)

internal val LightMoaColors = MoaColors(
    primary = MoaPalette.Coral,
    primaryLight = MoaPalette.CoralLight,
    primaryDark = MoaPalette.CoralDark,
    secondary = MoaPalette.SoftBlue,
    tertiary = MoaPalette.SageTeal,

    background = MoaPalette.White,
    backgroundBlush = MoaPalette.Blush,
    surface = MoaPalette.White,

    textPrimary = MoaPalette.Charcoal,
    textSecondary = MoaPalette.Slate,
    textHint = MoaPalette.Slate,
    textOnPrimary = MoaPalette.Charcoal,
    textLink = MoaPalette.CoralDark,

    border = MoaPalette.Grey,
    borderFocused = MoaPalette.Coral,
    divider = MoaPalette.GreyLight,

    tintMint = MoaPalette.Mint,
    tintPeach = MoaPalette.Peach,
    tintRose = MoaPalette.Rose,
    tintSky = MoaPalette.Sky,

    statusSafe = MoaPalette.Safe,
    statusAlmostFull = MoaPalette.AlmostFull,
    statusOverLimit = MoaPalette.OverLimit,
)
