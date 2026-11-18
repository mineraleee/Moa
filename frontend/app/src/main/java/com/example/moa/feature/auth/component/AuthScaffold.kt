package com.example.moa.feature.auth.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.example.moa.core.designsystem.component.MoaBackButton
import com.example.moa.core.designsystem.component.MoaHighlightedText
import com.example.moa.core.designsystem.component.MoaSvgImage
import com.example.moa.core.designsystem.theme.MoaTheme

//@param sheetTopOffset distance from the top of the screen to the top edge of the sheet.
@Composable
fun AuthScaffold(
    backgroundAsset: String,
    backgroundRatio: Float,
    sheetTopOffset: Dp,
    title: String,
    subtitle: String,
    subtitleEmphasis: String,
    onBackClick: () -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val minSheetHeight = maxHeight - sheetTopOffset

        MoaSvgImage(
            assetPath = backgroundAsset,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(backgroundRatio),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(sheetTopOffset))
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minSheetHeight)
                    .clip(MoaTheme.shapes.sheet)
                    .background(colors.surface)
                    .navigationBarsPadding()
                    .padding(horizontal = spacing.sheetHorizontal),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(spacing.xl))
                    Text(
                        text = title,
                        style = MoaTheme.typography.displayLarge,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(spacing.xs))
                    MoaHighlightedText(
                        text = subtitle,
                        highlight = subtitleEmphasis,
                        style = MoaTheme.typography.bodyLarge,
                        color = colors.textSecondary,
                        highlightStyle = SpanStyle(fontWeight = FontWeight.Bold),
                    )
                    Spacer(Modifier.height(spacing.xl))
                    content()
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = spacing.xl, bottom = spacing.lg),
                    content = footer,
                )
            }
        }

        Box(Modifier.statusBarsPadding().padding(start = spacing.xs, top = spacing.xs)) {
            MoaBackButton(onClick = onBackClick)
        }
    }
}
