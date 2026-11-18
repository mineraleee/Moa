package com.example.moa.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalMoaColors = staticCompositionLocalOf { LightMoaColors }
private val LocalMoaTypography = staticCompositionLocalOf { MoaTypography() }
private val LocalMoaSpacing = staticCompositionLocalOf { MoaSpacing() }
private val LocalMoaSizes = staticCompositionLocalOf { MoaSizes() }
private val LocalMoaShapes = staticCompositionLocalOf { MoaShapes() }

@Composable
fun MoaTheme(content: @Composable () -> Unit) {
    val colors = LightMoaColors
    val typography = MoaTypography()

    val materialColors = lightColorScheme(
        primary = colors.primary,
        onPrimary = colors.textOnPrimary,
        primaryContainer = colors.primaryLight,
        secondary = colors.secondary,
        tertiary = colors.tertiary,
        background = colors.background,
        onBackground = colors.textPrimary,
        surface = colors.surface,
        onSurface = colors.textPrimary,
        onSurfaceVariant = colors.textSecondary,
        outline = colors.border,
        outlineVariant = colors.divider,
        error = colors.statusOverLimit,
    )

    val materialTypography = Typography(
        displayLarge = typography.displayLarge,
        headlineMedium = typography.headline,
        titleLarge = typography.titleLarge,
        titleMedium = typography.titleMedium,
        titleSmall = typography.titleSmall,
        bodyLarge = typography.bodyMedium,
        bodyMedium = typography.bodySmall,
        bodySmall = typography.caption,
        labelLarge = typography.button,
    )

    CompositionLocalProvider(
        LocalMoaColors provides colors,
        LocalMoaTypography provides typography,
        LocalMoaSpacing provides MoaSpacing(),
        LocalMoaSizes provides MoaSizes(),
        LocalMoaShapes provides MoaShapes(),
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = materialTypography,
            content = content,
        )
    }
}

object MoaTheme {
    val colors: MoaColors
        @Composable @ReadOnlyComposable get() = LocalMoaColors.current
    val typography: MoaTypography
        @Composable @ReadOnlyComposable get() = LocalMoaTypography.current
    val spacing: MoaSpacing
        @Composable @ReadOnlyComposable get() = LocalMoaSpacing.current
    val sizes: MoaSizes
        @Composable @ReadOnlyComposable get() = LocalMoaSizes.current
    val shapes: MoaShapes
        @Composable @ReadOnlyComposable get() = LocalMoaShapes.current
}
