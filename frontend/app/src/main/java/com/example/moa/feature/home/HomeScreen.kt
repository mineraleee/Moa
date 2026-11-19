package com.example.moa.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaAvatar
import com.example.moa.core.designsystem.component.MoaSectionHeader
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Pocket
import com.example.moa.core.ui.PocketCard
import com.example.moa.core.ui.TransactionListCard
import com.example.moa.feature.home.component.CardCarousel
import com.example.moa.feature.home.component.MonthlyBudgetCard
import com.example.moa.feature.home.component.WeeklySpendingCard
import java.time.LocalDate

@Composable
fun HomeScreen(
    onAddCardClick: () -> Unit,
    onSeeAllPocketsClick: () -> Unit,
    viewModel: HomeViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        uiState = uiState,
        onNotificationsClick = { /* TODO: notifications */ },
        onAddCardClick = onAddCardClick,
        onCardSelected = viewModel::onCardSelected,
        onSeeAllPocketsClick = onSeeAllPocketsClick,
        onPocketClick = { /* TODO: pocket detail */ },
        onDaySelected = viewModel::onDaySelected,
        onSeeAllTransactionsClick = { /* TODO: transaction list */ },
    )
}

@Composable
fun HomeContent(
    uiState: HomeUiState,
    onNotificationsClick: () -> Unit,
    onAddCardClick: () -> Unit,
    onCardSelected: (String) -> Unit,
    onSeeAllPocketsClick: () -> Unit,
    onPocketClick: (Pocket) -> Unit,
    onDaySelected: (Int) -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    // Lighter than the blush page so the decorative circle stays visible.
    val decoration = colors.surface.copy(alpha = 0.6f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.backgroundBlush)
            .verticalScroll(rememberScrollState()),
    ) {
        // Header + cards, with a large soft circle behind the top-right corner.
        Box(
            Modifier.drawBehind {
                drawCircle(
                    color = decoration,
                    radius = 120.dp.toPx(),
                    center = Offset(size.width - 24.dp.toPx(), size.height * 0.42f),
                )
            }
        ) {
            Column(Modifier.statusBarsPadding()) {
                HomeHeader(
                    name = uiState.userName,
                    initial = uiState.userInitial,
                    onNotificationsClick = onNotificationsClick,
                    modifier = Modifier.padding(start = spacing.screenHorizontal, end = spacing.xs, top = spacing.md),
                )
                Spacer(Modifier.height(spacing.lg))
                MoaSectionHeader(
                    title = stringResource(R.string.home_my_cards),
                    actionText = stringResource(R.string.home_add_card),
                    onActionClick = onAddCardClick,
                    modifier = Modifier.padding(horizontal = spacing.screenHorizontal),
                )
                Spacer(Modifier.height(spacing.sm))
                CardCarousel(
                    cards = uiState.cards,
                    selectedCardId = uiState.selectedCardId,
                    onCardClick = { onCardSelected(it.id) },
                )
            }
        }

        Column(Modifier.padding(horizontal = spacing.screenHorizontal)) {
            Spacer(Modifier.height(spacing.lg))
            MonthlyBudgetCard(
                monthLabel = uiState.monthLabel,
                spent = uiState.spentThisMonth,
                budget = uiState.monthlyBudget,
                progress = uiState.budgetProgress,
                left = uiState.budgetLeft,
                dailyAverage = uiState.dailyAverage,
                daysLeft = uiState.daysLeft,
            )

            Spacer(Modifier.height(spacing.xl))
            MoaSectionHeader(
                title = stringResource(R.string.home_pockets),
                actionText = stringResource(R.string.home_see_all),
                onActionClick = onSeeAllPocketsClick,
            )
            Spacer(Modifier.height(spacing.sm))
            PocketGrid(pockets = uiState.pockets, onPocketClick = onPocketClick)

            Spacer(Modifier.height(spacing.xl))
            WeeklySpendingCard(
                week = uiState.week,
                total = uiState.weekTotal,
                selectedIndex = uiState.selectedDayIndex,
                onDayClick = onDaySelected,
            )

            Spacer(Modifier.height(spacing.xl))
            MoaSectionHeader(
                title = stringResource(R.string.home_recent_transactions),
                actionText = stringResource(R.string.home_see_all),
                onActionClick = onSeeAllTransactionsClick,
            )
            Spacer(Modifier.height(spacing.sm))
            TransactionListCard(transactions = uiState.recentTransactions)
            Spacer(Modifier.height(spacing.xl))
        }
    }
}

@Composable
private fun HomeHeader(
    name: String,
    initial: String,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
        MoaAvatar(initial = initial, size = 48.dp)
        Spacer(Modifier.width(MoaTheme.spacing.sm))
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.home_greeting, name),
                style = MoaTheme.typography.titleLarge,
                color = colors.textPrimary,
            )
            Text(
                text = stringResource(R.string.home_greeting_subtitle),
                style = MoaTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
        }
        IconButton(onClick = onNotificationsClick) {
            Icon(
                painter = painterResource(R.drawable.ic_bell),
                contentDescription = stringResource(R.string.cd_notifications),
                tint = colors.textPrimary,
                modifier = Modifier.size(MoaTheme.sizes.iconMedium + 2.dp),
            )
        }
    }
}

//Two-column grid
@Composable
private fun PocketGrid(
    pockets: List<Pocket>,
    onPocketClick: (Pocket) -> Unit,
) {
    val gap = MoaTheme.spacing.md
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        pockets.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { pocket ->
                    PocketCard(
                        pocket = pocket,
                        onClick = { onPocketClick(pocket) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 1600)
@Composable
private fun HomeContentPreview() {
    MoaTheme {
        HomeContent(
            uiState = createMockHomeState(LocalDate.of(2026, 11, 14)),
            onNotificationsClick = {},
            onAddCardClick = {},
            onCardSelected = {},
            onSeeAllPocketsClick = {},
            onPocketClick = {},
            onDaySelected = {},
            onSeeAllTransactionsClick = {},
        )
    }
}
