package com.example.moa.feature.pockets.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaCard
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.component.MoaTopBar
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.Transaction
import com.example.moa.core.network.ApiError
import com.example.moa.core.ui.ApiErrorText
import com.example.moa.core.ui.SetBudgetSheet
import com.example.moa.core.ui.TransactionListCard
import com.example.moa.core.ui.message
import com.example.moa.feature.home.component.MovePocketSheet
import com.example.moa.feature.pockets.component.PocketsSectionHeader
import com.example.moa.feature.pockets.detail.component.PocketBudgetCard
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun PocketDetailScreen(
    pocketId: String,
    onBackClick: () -> Unit,
    viewModel: PocketDetailViewModel = viewModel(key = "pocket_detail_$pocketId") {
        PocketDetailViewModel(pocketId)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Runs each time the screen becomes visible → fresh data.
    LaunchedEffect(Unit) { viewModel.onScreenShown() }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(viewModel.moveFeedback) {
        viewModel.moveFeedback.collect { feedback ->
            val message = when (feedback) {
                is MoveFeedback.Success -> context.getString(R.string.pocket_detail_moved_to, feedback.toPocketName)
                MoveFeedback.Failure -> context.getString(R.string.pocket_detail_move_failed)
            }
            scope.launch {
                // A newer result replaces the one still on screen.
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    PocketDetailContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        actions = PocketDetailActions(
            onBackClick = onBackClick,
            onRefresh = viewModel::onRefresh,
            onRetry = viewModel::onRetry,
            onDismissActionError = viewModel::onDismissActionError,
            onEditBudgetClick = viewModel::onEditBudgetClick,
            onBudgetSave = viewModel::onBudgetSave,
            onBudgetDismiss = viewModel::onBudgetDismiss,
            onTransactionClick = viewModel::onTransactionClick,
            onMoveToPocket = viewModel::onMoveToPocket,
            onMoveDismiss = viewModel::onMoveDismiss,
        ),
    )
}

/** All user actions on Pocket Detail, grouped to keep [PocketDetailContent]'s signature readable. */
data class PocketDetailActions(
    val onBackClick: () -> Unit = {},
    val onRefresh: () -> Unit = {},
    val onRetry: () -> Unit = {},
    val onDismissActionError: () -> Unit = {},
    val onEditBudgetClick: () -> Unit = {},
    val onBudgetSave: (Long) -> Unit = {},
    val onBudgetDismiss: () -> Unit = {},
    val onTransactionClick: (Transaction) -> Unit = {},
    val onMoveToPocket: (String) -> Unit = {},
    val onMoveDismiss: () -> Unit = {},
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketDetailContent(
    uiState: PocketDetailUiState,
    actions: PocketDetailActions,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val colors = MoaTheme.colors
    val pocket = uiState.pocket

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .background(colors.backgroundBlush),
        ) {
            MoaTopBar(
                title = pocket?.name.orEmpty(),
                subtitle = uiState.monthYearLabel,
                onBackClick = actions.onBackClick,
            )
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    uiState.isLoading && !uiState.hasData -> CircularProgressIndicator(
                        color = colors.primary,
                        modifier = Modifier.align(Alignment.Center),
                    )

                    uiState.loadError != null && !uiState.hasData -> PocketDetailLoadError(
                        error = uiState.loadError,
                        onRetry = actions.onRetry,
                        modifier = Modifier.align(Alignment.Center),
                    )

                    else -> PullToRefreshBox(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = actions.onRefresh,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        PocketDetailBody(uiState = uiState, actions = actions)
                    }
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(MoaTheme.spacing.md),
        )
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
    if (uiState.isEditingBudget && pocket != null) {
        SetBudgetSheet(
            pocket = pocket,
            monthLabel = uiState.monthYearLabel,
            isSaving = uiState.isSaving,
            onSave = actions.onBudgetSave,
            onDismiss = actions.onBudgetDismiss,
            error = uiState.actionError,
        )
    }
}

@Composable
private fun PocketDetailBody(
    uiState: PocketDetailUiState,
    actions: PocketDetailActions,
) {
    val spacing = MoaTheme.spacing
    val pocket = uiState.pocket ?: return
    val transactions = uiState.transactions

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal),
    ) {
        Spacer(Modifier.height(spacing.md))
        uiState.actionError?.let { error ->
            ApiErrorText(error = error, modifier = Modifier.clickable(onClick = actions.onDismissActionError))
        }
        PocketBudgetCard(pocket = pocket, onEditBudgetClick = actions.onEditBudgetClick)

        Spacer(Modifier.height(spacing.xl))
        PocketsSectionHeader(title = stringResource(R.string.pockets_transactions), count = transactions.size)
        Spacer(Modifier.height(spacing.sm))
        if (transactions.isEmpty()) {
            EmptyTransactionsCard()
        } else {
            TransactionListCard(
                transactions = transactions,
                pockets = uiState.pocketsById,
                onTransactionClick = actions.onTransactionClick,
            )
        }
        Spacer(Modifier.navigationBarsPadding().height(spacing.xl))
    }
}

@Composable
private fun EmptyTransactionsCard() {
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
                text = stringResource(R.string.pockets_transactions_empty_title),
                style = MoaTheme.typography.titleSmall,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(MoaTheme.spacing.xxs))
            Text(
                text = stringResource(R.string.pockets_transactions_empty_body),
                style = MoaTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PocketDetailLoadError(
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

// ---------------------------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------------------------

private val previewToday: LocalDate = LocalDate.of(2026, 11, 27)

private fun previewState(
    pocket: Pocket,
    transactions: List<Transaction> = PocketDetailMockData.foodTransactions,
) = PocketDetailUiState(
    today = previewToday,
    isLoading = false,
    pocket = pocket,
    pockets = PocketDetailMockData.allPockets,
    allTransactions = transactions,
)

/** Food: 84% → amber badge, 5 transactions. */
@Preview(showBackground = true, widthDp = 402, heightDp = 1100)
@Composable
private fun PocketDetailContentPreview() {
    MoaTheme { PocketDetailContent(uiState = previewState(PocketDetailMockData.food), actions = PocketDetailActions()) }
}

/** Shopping: 310k of 300k → red "Over". */
@Preview(showBackground = true, widthDp = 402, heightDp = 800)
@Composable
private fun PocketDetailOverBudgetPreview() {
    MoaTheme {
        PocketDetailContent(
            uiState = previewState(PocketDetailMockData.shoppingOver, transactions = emptyList()),
            actions = PocketDetailActions(),
        )
    }
}

/** Budget 0 → "No budget set" and a "Set Budget" button. */
@Preview(showBackground = true, widthDp = 402, heightDp = 800)
@Composable
private fun PocketDetailNoBudgetPreview() {
    MoaTheme { PocketDetailContent(uiState = previewState(PocketDetailMockData.noBudget), actions = PocketDetailActions()) }
}

/** Has a budget but no transactions. */
@Preview(showBackground = true, widthDp = 402, heightDp = 800)
@Composable
private fun PocketDetailEmptyPreview() {
    MoaTheme {
        PocketDetailContent(
            uiState = previewState(PocketDetailMockData.food, transactions = emptyList()),
            actions = PocketDetailActions(),
        )
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 600)
@Composable
private fun PocketDetailLoadingPreview() {
    MoaTheme { PocketDetailContent(uiState = PocketDetailUiState(today = previewToday), actions = PocketDetailActions()) }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 600)
@Composable
private fun PocketDetailErrorPreview() {
    MoaTheme {
        PocketDetailContent(
            uiState = PocketDetailUiState(today = previewToday, isLoading = false, loadError = ApiError.Unreachable),
            actions = PocketDetailActions(),
        )
    }
}
