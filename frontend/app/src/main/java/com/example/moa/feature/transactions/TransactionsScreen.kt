package com.example.moa.feature.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaFilterChip
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.component.MoaTopBar
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.AssignedBy
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.PocketCategory
import com.example.moa.core.model.Transaction
import com.example.moa.core.network.ApiError
import com.example.moa.core.ui.ApiErrorText
import com.example.moa.core.ui.TransactionListCard
import com.example.moa.core.ui.message
import com.example.moa.core.ui.rememberScrollStateFromTop
import com.example.moa.core.util.formatWon
import com.example.moa.feature.home.component.MovePocketSheet
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TransactionsScreen(
    onBackClick: () -> Unit,
    viewModel: TransactionsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Runs each time the screen becomes visible → fresh data.
    LaunchedEffect(Unit) { viewModel.onScreenShown() }

    TransactionsContent(
        uiState = uiState,
        actions = TransactionsActions(
            onBackClick = onBackClick,
            onRefresh = viewModel::onRefresh,
            onRetry = viewModel::onRetry,
            onPocketFilterSelected = viewModel::onPocketFilterSelected,
            onDismissActionError = viewModel::onDismissActionError,
            onTransactionClick = viewModel::onTransactionClick,
            onMoveToPocket = viewModel::onMoveToPocket,
            onMoveDismiss = viewModel::onMoveDismiss,
        ),
    )
}

/** All user actions on the transaction list, grouped to keep [TransactionsContent]'s signature readable. */
data class TransactionsActions(
    val onBackClick: () -> Unit = {},
    val onRefresh: () -> Unit = {},
    val onRetry: () -> Unit = {},
    val onPocketFilterSelected: (String?) -> Unit = {},
    val onDismissActionError: () -> Unit = {},
    val onTransactionClick: (Transaction) -> Unit = {},
    val onMoveToPocket: (String) -> Unit = {},
    val onMoveDismiss: () -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsContent(
    uiState: TransactionsUiState,
    actions: TransactionsActions,
) {
    val colors = MoaTheme.colors

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.backgroundBlush),
    ) {
        MoaTopBar(
            title = stringResource(R.string.transactions_title),
            subtitle = stringResource(R.string.transactions_subtitle),
            onBackClick = actions.onBackClick,
        )
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when {
                uiState.isLoading && !uiState.hasData -> CircularProgressIndicator(
                    color = colors.primary,
                    modifier = Modifier.align(Alignment.Center),
                )

                uiState.loadError != null && !uiState.hasData -> LoadError(
                    error = uiState.loadError,
                    onRetry = actions.onRetry,
                    modifier = Modifier.align(Alignment.Center),
                )

                else -> PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = actions.onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    TransactionsBody(uiState = uiState, actions = actions)
                }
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
private fun TransactionsBody(
    uiState: TransactionsUiState,
    actions: TransactionsActions,
) {
    val spacing = MoaTheme.spacing
    val days = uiState.days

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollStateFromTop()),
    ) {
        Spacer(Modifier.height(spacing.md))
        if (uiState.pockets.isNotEmpty()) {
            PocketFilterRow(
                pockets = uiState.pockets,
                selectedPocketId = uiState.selectedPocketId,
                onSelected = actions.onPocketFilterSelected,
            )
            Spacer(Modifier.height(spacing.md))
        }

        Column(Modifier.padding(horizontal = spacing.screenHorizontal)) {
            uiState.actionError?.let { error ->
                ApiErrorText(error = error, modifier = Modifier.clickable(onClick = actions.onDismissActionError))
            }
            if (days.isEmpty()) {
                EmptyTransactions(isFiltered = uiState.selectedPocketId != null)
            } else {
                days.forEach { day ->
                    DayHeader(day = day, today = uiState.today)
                    Spacer(Modifier.height(spacing.xs))
                    TransactionListCard(
                        transactions = day.transactions,
                        pockets = uiState.pocketsById,
                        onTransactionClick = actions.onTransactionClick,
                    )
                    Spacer(Modifier.height(spacing.lg))
                }
            }
            Spacer(Modifier.height(spacing.lg))
        }
    }
}

/** "All" + one chip per pocket; scrolls horizontally when there are many pockets. */
@Composable
private fun PocketFilterRow(
    pockets: List<Pocket>,
    selectedPocketId: String?,
    onSelected: (String?) -> Unit,
) {
    val spacing = MoaTheme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal),
    ) {
        MoaFilterChip(
            text = stringResource(R.string.transactions_filter_all),
            selected = selectedPocketId == null,
            onClick = { onSelected(null) },
        )
        pockets.forEach { pocket ->
            MoaFilterChip(
                text = pocket.name,
                selected = pocket.id == selectedPocketId,
                onClick = { onSelected(pocket.id) },
            )
        }
    }
}

private val DayFormat = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)
private val DayWithYearFormat = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US)

/** "Today" / "Yesterday" / "Fri, Nov 28" on the left, the day's total spending on the right. */
@Composable
private fun DayHeader(day: TransactionDay, today: LocalDate) {
    val colors = MoaTheme.colors
    val date = day.date
    val label = when {
        date == null -> stringResource(R.string.transactions_unknown_date)
        date == today -> stringResource(R.string.transactions_today)
        date == today.minusDays(1) -> stringResource(R.string.transactions_yesterday)
        date.year == today.year -> date.format(DayFormat)
        else -> date.format(DayWithYearFormat)
    }
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text = label, style = MoaTheme.typography.titleSmall, color = colors.textPrimary)
        if (day.totalSpent > 0) {
            Text(text = day.totalSpent.formatWon(), style = MoaTheme.typography.bodySmall, color = colors.textSecondary)
        }
    }
}

@Composable
private fun EmptyTransactions(isFiltered: Boolean) {
    val colors = MoaTheme.colors
    MoaCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = MoaTheme.spacing.xxl, horizontal = MoaTheme.spacing.lg),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_credit_card),
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(MoaTheme.sizes.iconMedium + 8.dp),
            )
            Spacer(Modifier.height(MoaTheme.spacing.sm))
            Text(
                text = stringResource(R.string.transactions_empty_title),
                style = MoaTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(MoaTheme.spacing.xxs))
            Text(
                text = stringResource(
                    if (isFiltered) R.string.transactions_empty_filtered else R.string.transactions_empty_body
                ),
                style = MoaTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LoadError(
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

@Preview(showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun TransactionsContentPreview() {
    val now = OffsetDateTime.of(2026, 12, 1, 14, 5, 0, 0, ZoneOffset.ofHours(9))
    MoaTheme {
        TransactionsContent(
            uiState = TransactionsUiState(today = LocalDate.of(2026, 12, 1), isLoading = false).withData(
                transactions = listOf(
                    Transaction("t1", "acc_002", "GS25 역삼점", 3_200, true, now, "food", AssignedBy.KEYWORD),
                    Transaction("t2", "acc_002", "스타벅스 강남점", 5_600, true, now.minusHours(5), "food", AssignedBy.KEYWORD),
                    Transaction("t3", "acc_002", "카카오T", 12_400, true, now.minusDays(1), "transport", AssignedBy.KEYWORD),
                    Transaction("t4", "acc_002", "쿠팡(주)", 45_900, true, now.minusDays(4), "shopping", AssignedBy.USER),
                ),
                pockets = listOf(
                    Pocket("food", "Food", PocketCategory.FOOD, budget = 300_000, spent = 8_800),
                    Pocket("transport", "Transport", PocketCategory.TRANSPORT, budget = 0, spent = 12_400),
                    Pocket("shopping", "Shopping", PocketCategory.SHOPPING, budget = 0, spent = 45_900),
                ),
            ),
            actions = TransactionsActions(),
        )
    }
}
