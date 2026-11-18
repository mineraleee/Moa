package com.example.moa.core.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle

/**
 * Text where the first occurrence of [highlight] inside [text] gets [highlightStyle].
 * e.g. "Every Won Finds Its **Pocket**" or "...going? **Your pockets are right here.**"
 */
@Composable
fun MoaHighlightedText(
    text: String,
    highlight: String,
    style: TextStyle,
    color: Color,
    highlightStyle: SpanStyle,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
) {
    val annotated = remember(text, highlight, highlightStyle) {
        buildAnnotatedString {
            val start = text.indexOf(highlight)
            if (highlight.isEmpty() || start < 0) {
                append(text)
            } else {
                append(text.substring(0, start))
                withStyle(highlightStyle) { append(highlight) }
                append(text.substring(start + highlight.length))
            }
        }
    }
    Text(text = annotated, style = style, color = color, textAlign = textAlign, modifier = modifier)
}
//Clickable fragment
data class TextLink(val text: String, val onClick: () -> Unit)
@Composable
fun MoaLinkText(
    text: String,
    links: List<TextLink>,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    linkStyle: SpanStyle = SpanStyle(fontWeight = FontWeight.Bold),
    textAlign: TextAlign = TextAlign.Center,
) {
    val annotated: AnnotatedString = buildAnnotatedString {
        var cursor = 0
        links
            .mapNotNull { link -> text.indexOf(link.text).takeIf { it >= 0 }?.let { it to link } }
            .sortedBy { it.first }
            .forEach { (start, link) ->
                if (start < cursor) return@forEach
                append(text.substring(cursor, start))
                withLink(
                    LinkAnnotation.Clickable(
                        tag = link.text,
                        styles = TextLinkStyles(style = linkStyle),
                        linkInteractionListener = { link.onClick() },
                    )
                ) { append(link.text) }
                cursor = start + link.text.length
            }
        append(text.substring(cursor))
    }
    Text(text = annotated, style = style, color = color, textAlign = textAlign, modifier = modifier)
}
