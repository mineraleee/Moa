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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaDashedButton
import com.example.moa.core.designsystem.component.MoaPageIndicator
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.PaymentCard
import com.example.moa.core.util.formatWon

private val CardHeight = 156.dp

//Swipeable "My Cards" carousel; the next card peeks in from the right. Tap a card to select it.
@Composable
fun CardCarousel(
    cards: List<PaymentCard>,
    selectedCardId: String?,
    onCardClick: (PaymentCard) -> Unit,
    onConnectBankClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MoaTheme.spacing
    if (cards.isEmpty()) {
        MoaDashedButton(
            text = stringResource(R.string.home_connect_bank),
            onClick = onConnectBankClick,
            modifier = modifier
                .padding(horizontal = spacing.screenHorizontal)
                .height(CardHeight),
        )
        return
    }
    val pagerState = rememberPagerState(
        initialPage = cards.indexOfFirst { it.id == selectedCardId }.coerceAtLeast(0),
        pageCount = { cards.size },
    )
    val cardColors = listOf(MoaTheme.colors.primaryLight, MoaTheme.colors.secondary, MoaTheme.colors.tertiary)

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(start = spacing.screenHorizontal, end = spacing.huge),
            pageSpacing = spacing.sm,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val card = cards[page]
            PaymentCardItem(
                card = card,
                isSelected = card.id == selectedCardId,
                background = cardColors[page % cardColors.size],
                onClick = { onCardClick(card) },
            )
        }
        Spacer(Modifier.height(spacing.sm))
        MoaPageIndicator(
            pageCount = cards.size,
            currentPage = pagerState.currentPage,
            activeColor = MoaTheme.colors.primary,
            inactiveColor = MoaTheme.colors.divider,
            dotSize = 6.dp,
            activeWidth = 24.dp,
            spacing = spacing.xxs,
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
