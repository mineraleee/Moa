@file:OptIn(ExperimentalTextApi::class)

package com.example.moa.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.moa.R

/** Titles & numbers. */
val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_extrabold, FontWeight.ExtraBold),
)

/** Body text & labels (variable font). Hangul falls back to the system Noto Sans KR. */
val Inter = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
        Font(
            resId = R.font.inter_variable,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
        )
    }
)

private val NoExtraPadding = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun poppins(weight: FontWeight, size: Int, lineHeight: Int) = TextStyle(
    fontFamily = Poppins,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    lineHeightStyle = NoExtraPadding,
)

private fun inter(weight: FontWeight, size: Int, lineHeight: Int) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    lineHeightStyle = NoExtraPadding,
)

@Immutable
data class MoaTypography(
    // Titles — Poppins
    val displayLarge: TextStyle = poppins(FontWeight.Bold, 26, 34),
    val headline: TextStyle = poppins(FontWeight.Bold, 22, 30),
    val titleLarge: TextStyle = poppins(FontWeight.SemiBold, 20, 28),
    val titleMedium: TextStyle = poppins(FontWeight.SemiBold, 17, 24),
    val titleSmall: TextStyle = poppins(FontWeight.Medium, 15, 22),
    val button: TextStyle = poppins(FontWeight.Medium, 15, 22),

    // Numbers — Poppins
    val amountLarge: TextStyle = poppins(FontWeight.Bold, 28, 36),
    val amountMedium: TextStyle = poppins(FontWeight.SemiBold, 18, 26),
    val amountSmall: TextStyle = poppins(FontWeight.Medium, 13, 18),

    // Body text and labels — Inter
    val bodyLarge: TextStyle = inter(FontWeight.Normal, 15, 22),
    val bodyMedium: TextStyle = inter(FontWeight.Normal, 14, 20),
    val bodySmall: TextStyle = inter(FontWeight.Normal, 13, 18),
    val label: TextStyle = inter(FontWeight.Normal, 14, 20),
    val labelSmall: TextStyle = inter(FontWeight.Medium, 13, 18),
    val caption: TextStyle = inter(FontWeight.Normal, 12, 16),
)
