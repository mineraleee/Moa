package com.example.moa.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaPageIndicator
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.PaymentCard
import com.example.moa.core.util.formatWon

private val CardHeight = 156.dp

@Composable
fun CardCarousel(
    cards: List<PaymentCard>,
    selectedCardId: String?,
    onCardClick: (PaymentCard) -> Unit,
    onConnectBankClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MoaTheme.spacing
    val pageCount = cards.size + 1 // + "Connect a bank"
    val pagerState = rememberPagerState(
        initialPage = cards.indexOfFirst { it.id == selectedCardId }.coerceAtLeast(0),
        pageCount = { pageCount },
    )
    val cardColors = listOf(MoaTheme.colors.primaryLight, MoaTheme.colors.secondary, MoaTheme.colors.tertiary)

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(start = spacing.screenHorizontal, end = spacing.huge),
            pageSpacing = spacing.sm,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val card = cards.getOrNull(page)
            if (card != null) {
                PaymentCardItem(
                    card = card,
                    isSelected = card.id == selectedCardId,
                    background = cardColors[page % cardColors.size],
                    onClick = { onCardClick(card) },
                )
            } else {
                AddBankCard(
                    isFirstBank = cards.isEmpty(),
                    onClick = onConnectBankClick,
                    // Last page: nothing peeks after it, so stretch it into the right "peek" gap
                    // (end padding − screen margin) to line up with "Add card" above.
                    modifier = Modifier.extendToEnd(spacing.huge - spacing.screenHorizontal),
                )
            }
        }
        Spacer(Modifier.height(spacing.sm))
        MoaPageIndicator(
            pageCount = pageCount,
            currentPage = pagerState.currentPage,
            activeColor = MoaTheme.colors.primary,
            inactiveColor = MoaTheme.colors.divider,
            dotSize = 6.dp,
            activeWidth = 24.dp,
            spacing = spacing.xxs,
        )
    }
}

// Extra wider for the end
private fun Modifier.extendToEnd(extra: Dp): Modifier = layout { measurable, constraints ->
    val extraPx = extra.roundToPx().coerceAtLeast(0)
    val width = constraints.maxWidth + extraPx
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(0, 0) }
}

/** Dashed "Connect a bank" card shown after the user's cards. */
@Composable
private fun AddBankCard(
    isFirstBank: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    val shape = MoaTheme.shapes.large

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(CardHeight)
            .clip(shape)
            .background(colors.surface.copy(alpha = 0.7f))
            .drawBehind {
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    color = colors.primaryLight,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx())),
                    ),
                )
            }
            .clickable(onClick = onClick)
            .padding(MoaTheme.spacing.md),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.tintRose),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = null,
                tint = colors.primaryDark,
                modifier = Modifier.size(MoaTheme.sizes.iconMedium),
            )
        }
        Spacer(Modifier.height(MoaTheme.spacing.sm))
        Text(
            text = stringResource(R.string.home_add_bank_title),
            style = MoaTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(if (isFirstBank) R.string.home_add_bank_subtitle_first else R.string.home_add_bank_subtitle),
            style = MoaTheme.typography.caption,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PaymentCardItem(
    card: PaymentCard,
    isSelected: Boolean,
    background: Color,
    onClick: () -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    val decoration = Color.White.copy(alpha = 0.18f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(CardHeight)
            .clip(MoaTheme.shapes.large)
            .background(background)
            // Soft decorative circle in the top-right corner.
            .drawBehind {
                drawCircle(
                    color = decoration,
                    radius = size.height * 0.62f,
                    center = Offset(size.width * 0.88f, size.height * 0.18f),
                )
            }
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.lg, vertical = spacing.md),
    ) {
        Column {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = card.bankName, style = MoaTheme.typography.titleSmall, color = colors.textPrimary)
                if (isSelected) {
                    Text(
                        text = stringResource(R.string.home_card_selected),
                        style = MoaTheme.typography.bodySmall,
                        color = colors.textPrimary,
                        modifier = Modifier
                            .clip(MoaTheme.shapes.pill)
                            .background(colors.surface)
                            .padding(horizontal = spacing.sm, vertical = spacing.xxs),
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.home_card_spent),
                style = MoaTheme.typography.bodySmall,
                color = colors.textPrimary.copy(alpha = 0.75f),
            )
            Text(text = card.spentThisMonth.formatWon(), style = MoaTheme.typography.amountLarge, color = colors.textPrimary)
            card.cardLast4?.let { last4 ->
                Spacer(Modifier.height(spacing.xxs))
                Text(
                    text = stringResource(R.string.home_card_masked, last4),
                    style = MoaTheme.typography.bodySmall,
                    color = colors.textPrimary,
                )
            }
        }
    }
}
