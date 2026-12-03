package com.example.moa.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaAvatar
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.component.MoaSectionHeader
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.AssignedBy
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.PocketCategory
import com.example.moa.core.model.Transaction
import com.example.moa.core.network.ApiError
import com.example.moa.core.ui.ApiErrorText
import com.example.moa.core.ui.rememberScrollStateFromTop
import com.example.moa.core.ui.PocketCard
import com.example.moa.core.ui.TransactionListCard
import com.example.moa.core.ui.message
import com.example.moa.feature.home.component.CardCarousel
import com.example.moa.feature.home.component.MonthlyBudgetCard
import com.example.moa.feature.home.component.MovePocketSheet
import com.example.moa.feature.home.component.WeeklySpendingCard
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Composable
fun HomeScreen(
    onAddCardClick: () -> Unit,
    onSeeAllPocketsClick: () -> Unit,
    onPocketClick: (pocketId: String) -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
    onNotificationsClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val unreadNotificationCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()

    // Runs each time Home becomes visible (e.g. back from Connect Bank) → fresh data.
    // Every time Home is (re)shown: first open, back from another screen, and back from the
    // background (e.g. after a push arrived while the app was closed) → fresh data and badge.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onScreenShown() }

    HomeContent(
        uiState = uiState,
        unreadNotificationCount = unreadNotificationCount,
        actions = HomeActions(
            onRefresh = viewModel::onRefresh,
            onRetry = viewModel::onRetry,
            onNotificationsClick = onNotificationsClick,
            onAddCardClick = onAddCardClick,
            onCardSelected = viewModel::onCardSelected,
            onSeeAllPocketsClick = onSeeAllPocketsClick,
            onPocketClick = onPocketClick,
            onDaySelected = viewModel::onDaySelected,
            onSeeAllTransactionsClick = onSeeAllTransactionsClick,
            onTransactionClick = viewModel::onTransactionClick,
            onDismissActionError = viewModel::onDismissActionError,
            onMoveToPocket = viewModel::onMoveToPocket,
            onMoveDismiss = viewModel::onMoveDismiss,
        ),
    )
}

/** All user actions on Home, grouped to keep [HomeContent]'s signature readable. */
data class HomeActions(
    val onRefresh: () -> Unit = {},
    val onRetry: () -> Unit = {},
    val onNotificationsClick: () -> Unit = {},
    val onAddCardClick: () -> Unit = {},
    val onCardSelected: (String) -> Unit = {},
    val onSeeAllPocketsClick: () -> Unit = {},
    val onPocketClick: (pocketId: String) -> Unit = {},
    val onDaySelected: (Int) -> Unit = {},
    val onSeeAllTransactionsClick: () -> Unit = {},
    val onTransactionClick: (Transaction) -> Unit = {},
    val onDismissActionError: () -> Unit = {},
    val onMoveToPocket: (String) -> Unit = {},
    val onMoveDismiss: () -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    actions: HomeActions,
    unreadNotificationCount: Int = 0,
) {
    val colors = MoaTheme.colors

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.backgroundBlush),
    ) {
        when {
            uiState.isLoading && !uiState.hasData -> CircularProgressIndicator(
                color = colors.primary,
                modifier = Modifier.align(Alignment.Center),
            )

            uiState.loadError != null && !uiState.hasData -> HomeLoadError(
                error = uiState.loadError,
                onRetry = actions.onRetry,
                modifier = Modifier.align(Alignment.Center),
            )

            else -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = actions.onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                HomeBody(uiState = uiState, actions = actions, unreadNotificationCount = unreadNotificationCount)
            }
        }
    }

    uiState.movingTransaction?.let { transaction ->
        MovePocketSheet(
            transaction = transaction,
            pockets = uiState.pockets,
            isSaving = uiState.isSaving,
            onPocketSelected = actions.onMoveToPocket,
            onDismiss = actions.onMoveDismiss,
        )
    }
}

@Composable
private fun HomeBody(
    uiState: HomeUiState,
    actions: HomeActions,
    unreadNotificationCount: Int,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing
    // Lighter than the blush page so the decorative circle stays visible.
    val decoration = colors.surface.copy(alpha = 0.6f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollStateFromTop()),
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
                    unreadNotificationCount = unreadNotificationCount,
                    onNotificationsClick = actions.onNotificationsClick,
                    modifier = Modifier.padding(start = spacing.screenHorizontal, end = spacing.xs, top = spacing.md),
                )
                Spacer(Modifier.height(spacing.lg))
                MoaSectionHeader(
                    title = stringResource(R.string.home_my_cards),
                    actionText = stringResource(R.string.home_add_card),
                    onActionClick = actions.onAddCardClick,
                    modifier = Modifier.padding(horizontal = spacing.screenHorizontal),
                )
                Spacer(Modifier.height(spacing.sm))
                CardCarousel(
                    cards = uiState.cards,
                    selectedCardId = uiState.selectedCardId,
                    onCardClick = { actions.onCardSelected(it.id) },
                    onConnectBankClick = actions.onAddCardClick,
                )
            }
        }

        Column(Modifier.padding(horizontal = spacing.screenHorizontal)) {
            uiState.actionError?.let { error ->
                Spacer(Modifier.height(spacing.md))
                ApiErrorText(error = error, modifier = Modifier.clickable(onClick = actions.onDismissActionError))
            }
            Spacer(Modifier.height(spacing.lg))
            MonthlyBudgetCard(
                monthLabel = uiState.monthLabel,
                spent = uiState.spentThisMonth,
                budget = uiState.monthlyBudget,
                progress = uiState.budgetProgress,
                hasBudget = uiState.hasBudget,
                left = uiState.budgetLeft,
                dailyAverage = uiState.dailyAverage,
                daysLeft = uiState.daysLeft,
            )

            Spacer(Modifier.height(spacing.xl))
            MoaSectionHeader(
                title = stringResource(R.string.home_pockets),
                actionText = stringResource(R.string.home_see_all),
                onActionClick = actions.onSeeAllPocketsClick,
            )
            Spacer(Modifier.height(spacing.xxs))
            Text(
                text = stringResource(R.string.home_pockets_hint),
                style = MoaTheme.typography.caption,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(spacing.sm))
            PocketGrid(pockets = uiState.pockets, onPocketClick = actions.onPocketClick)

            Spacer(Modifier.height(spacing.xl))
            WeeklySpendingCard(
                week = uiState.week,
                total = uiState.weekTotal,
                selectedIndex = uiState.selectedDayIndex,
                onDayClick = actions.onDaySelected,
            )

            Spacer(Modifier.height(spacing.xl))
            MoaSectionHeader(
                title = stringResource(R.string.home_recent_transactions),
                actionText = stringResource(R.string.home_see_all),
                onActionClick = actions.onSeeAllTransactionsClick,
            )
            Spacer(Modifier.height(spacing.sm))
            if (uiState.recentTransactions.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_no_transactions),
                    style = MoaTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            } else {
                TransactionListCard(
                    transactions = uiState.recentTransactions,
                    pockets = uiState.pocketsById,
                    onTransactionClick = actions.onTransactionClick,
                )
            }
            Spacer(Modifier.height(spacing.xl))
        }
    }
}

@Composable
private fun HomeLoadError(
    error: ApiError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(MoaTheme.spacing.xl),
    ) {
        Text(
            text = error.message(),
            style = MoaTheme.typography.bodyMedium,
            color = MoaTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(MoaTheme.spacing.lg))
        MoaPrimaryButton(text = stringResource(R.string.action_retry), onClick = onRetry)
    }
}

@Composable
private fun HomeHeader(
    name: String?,
    initial: String,
    unreadNotificationCount: Int,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MoaTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
        MoaAvatar(initial = initial, size = 48.dp)
        Spacer(Modifier.width(MoaTheme.spacing.sm))
        Column(Modifier.weight(1f)) {
            Text(
                text = if (name != null) {
                    stringResource(R.string.home_greeting, name)
                } else {
                    stringResource(R.string.home_greeting_anonymous)
                },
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
            BadgedBox(
                badge = {
                    if (unreadNotificationCount > 0) {
                        Badge(containerColor = colors.statusOverLimit, contentColor = colors.surface) {
                            Text(if (unreadNotificationCount > 9) "9+" else unreadNotificationCount.toString())
                        }
                    }
                },
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_bell),
                    contentDescription = stringResource(R.string.cd_notifications),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(MoaTheme.sizes.iconMedium + 2.dp),
                )
            }
        }
    }
}

//Two-column grid
@Composable
private fun PocketGrid(
    pockets: List<Pocket>,
    onPocketClick: (pocketId: String) -> Unit,
) {
    val gap = MoaTheme.spacing.md
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        pockets.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { pocket ->
                    PocketCard(
                        pocket = pocket,
                        onClick = { onPocketClick(pocket.id) },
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
    val now = OffsetDateTime.of(2026, 11, 20, 14, 5, 0, 0, ZoneOffset.ofHours(9))
    MoaTheme {
        HomeContent(
            uiState = HomeUiState(
                today = LocalDate.of(2026, 11, 20),
                isLoading = false,
                userName = "CAUde",
                pockets = listOf(
                    Pocket("food", "Food", PocketCategory.FOOD, budget = 500_000, spent = 420_000),
                    Pocket("shopping", "Shopping", PocketCategory.SHOPPING, budget = 300_000, spent = 310_000),
                    Pocket("transport", "Transport", PocketCategory.TRANSPORT, budget = 200_000, spent = 96_000),
                    Pocket("fun", "Fun", PocketCategory.FUN, budget = 0, spent = 12_000),
                ),
                transactions = listOf(
                    Transaction("t1", "acc_002", "GS25 역삼점", 3_200, true, now, "food", AssignedBy.KEYWORD),
                    Transaction("t2", "acc_002", "카카오T", 12_400, true, now.minusDays(1), "transport", AssignedBy.KEYWORD),
                ),
                selectedCardId = "acc_002",
            ),
            actions = HomeActions(),
            unreadNotificationCount = 3,
        )
    }
}
