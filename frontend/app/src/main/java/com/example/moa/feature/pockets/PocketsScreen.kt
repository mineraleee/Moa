package com.example.moa.feature.pockets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moa.R
import com.example.moa.core.designsystem.component.MoaPrimaryButton
import com.example.moa.core.designsystem.theme.MoaTheme
import com.example.moa.core.model.MonthlySpending
import com.example.moa.core.model.Pocket
import com.example.moa.core.network.ApiError
import com.example.moa.core.ui.ApiErrorText
import com.example.moa.core.ui.SetBudgetSheet
import com.example.moa.core.ui.message
import com.example.moa.feature.pockets.component.AddPocketSheet
import com.example.moa.feature.pockets.component.NewPocketCard
import com.example.moa.feature.pockets.component.PastMonthSummaryCard
import com.example.moa.feature.pockets.component.PocketOverviewCard
import com.example.moa.feature.pockets.component.PocketPickerSheet
import com.example.moa.feature.pockets.component.PocketsHeader
import com.example.moa.feature.pockets.component.PocketsSectionHeader
import com.example.moa.feature.pockets.component.PocketsSummaryCard
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun PocketsScreen(
    onPocketClick: (Pocket) -> Unit = {},
    viewModel: PocketsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Runs each time the tab becomes visible → fresh data.
    LaunchedEffect(Unit) { viewModel.onScreenShown() }

    PocketsContent(
        uiState = uiState,
        actions = PocketsActions(
            onRefresh = viewModel::onRefresh,
            onRetry = viewModel::onRetry,
            onMonthSelected = viewModel::onMonthSelected,
            onDismissActionError = viewModel::onDismissActionError,
            onPocketClick = onPocketClick,
            onSetBudgetClick = viewModel::openPicker,
            onPickerDismiss = viewModel::closePicker,
            onPocketSelected = viewModel::onPocketSelected,
            onBudgetSave = viewModel::saveBudget,
            onBudgetDismiss = viewModel::closeEditor,
            onAddPocketClick = viewModel::openAddPocket,
            onAddPocketDismiss = viewModel::closeAddPocket,
            onCreatePocket = viewModel::createPocket,
        ),
    )
}

/** All user actions on the Pockets tab, grouped to keep [PocketsContent]'s signature readable. */
data class PocketsActions(
    val onRefresh: () -> Unit = {},
    val onRetry: () -> Unit = {},
    val onDismissActionError: () -> Unit = {},
    /** TODO(Pocket Detail): navigate to the detail screen of this pocket. */
    val onPocketClick: (Pocket) -> Unit = {},
    /** Header month picker: this month → live pockets; a past month → only what was spent. */
    val onMonthSelected: (YearMonth) -> Unit = {},
    /** Opens the "Choose a pocket" picker; the chosen pocket's budget is then edited. */
    val onSetBudgetClick: () -> Unit = {},
    val onPickerDismiss: () -> Unit = {},
    val onPocketSelected: (Pocket) -> Unit = {},
    val onBudgetSave: (Long) -> Unit = {},
    val onBudgetDismiss: () -> Unit = {},
    /** Opens the "Create New Pocket" sheet. Shared by the summary button and the grid card. */
    val onAddPocketClick: () -> Unit = {},
    val onAddPocketDismiss: () -> Unit = {},
    val onCreatePocket: (name: String, budget: Long) -> Unit = { _, _ -> },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketsContent(
    uiState: PocketsUiState,
    actions: PocketsActions,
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

            uiState.loadError != null && !uiState.hasData -> PocketsLoadError(
                error = uiState.loadError,
                onRetry = actions.onRetry,
                modifier = Modifier.align(Alignment.Center),
            )

            else -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing || uiState.isLoadingMonth,
                onRefresh = actions.onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                PocketsBody(uiState = uiState, actions = actions)
            }
        }
    }

    if (uiState.isPickerOpen) {
        PocketPickerSheet(
            pockets = uiState.pockets,
            onPocketSelected = actions.onPocketSelected,
            onDismiss = actions.onPickerDismiss,
        )
    }
    if (uiState.isAddPocketOpen) {
        AddPocketSheet(
            isCreating = uiState.isCreatingPocket,
            error = uiState.createPocketError,
            onCreate = actions.onCreatePocket,
            onDismiss = actions.onAddPocketDismiss,
        )
    }
    uiState.editingPocket?.let { pocket ->
        SetBudgetSheet(
            pocket = pocket,
            monthLabel = uiState.monthYearLabel,
            isSaving = uiState.isSavingBudget,
            onSave = actions.onBudgetSave,
            onDismiss = actions.onBudgetDismiss,
            error = uiState.saveBudgetError,
        )
    }
}

@Composable
private fun PocketsBody(
    uiState: PocketsUiState,
    actions: PocketsActions,
) {
    val colors = MoaTheme.colors
    val spacing = MoaTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal),
    ) {
        Spacer(Modifier.height(spacing.md))
        PocketsHeader(
            name = uiState.userName,
            initial = uiState.userInitial,
            monthYearLabel = uiState.monthYearLabel,
            monthShortLabel = uiState.monthShortLabel,
            months = uiState.months,
            selectedMonth = uiState.shownMonth,
            onMonthSelected = actions.onMonthSelected,
        )

        uiState.actionError?.let { error ->
            Spacer(Modifier.height(spacing.md))
            ApiErrorText(error = error, modifier = Modifier.clickable(onClick = actions.onDismissActionError))
        }

        Spacer(Modifier.height(spacing.lg))
        if (uiState.isPastMonth) {
            PastMonthSummaryCard(
                spent = uiState.totalSpent,
                monthLabel = uiState.monthYearLabel,
                paymentCount = uiState.pastPaymentCount,
                isLoading = uiState.pastSpending == null,
            )
        } else {
            PocketsSummaryCard(
                spent = uiState.totalSpent,
                budget = uiState.totalBudget,
                percentUsed = uiState.percentUsed,
                progress = uiState.progress,
                remaining = uiState.remaining,
                overBy = uiState.overBy,
                onSetBudgetClick = actions.onSetBudgetClick,
                onAddPocketClick = actions.onAddPocketClick,
            )
        }

        Spacer(Modifier.height(spacing.xl))
        PocketsSectionHeader(title = stringResource(R.string.pockets_your_pockets), count = uiState.pockets.size)
        Spacer(Modifier.height(spacing.sm))
        if (uiState.pockets.isEmpty()) {
            Text(
                text = stringResource(R.string.pockets_empty),
                style = MoaTheme.typography.bodySmall,
                color = colors.textSecondary,
            )
            Spacer(Modifier.height(spacing.sm))
        }
        PocketGrid(
            pockets = uiState.shownPockets,
            // Past month: each pocket's share of that month instead of its budget; no "+ New Pocket".
            shareOfMonth = if (uiState.isPastMonth) uiState.shareOfMonth else null,
            onPocketClick = actions.onPocketClick,
            onNewPocketClick = actions.onAddPocketClick,
        )
        Spacer(Modifier.height(spacing.xl))
    }
}

/**
 * Two-column grid. This month: the last slot is the "+ New Pocket" card.
 * Past month ([shareOfMonth] non-null): no "+ New Pocket", cards show their share of the month.
 */
@Composable
private fun PocketGrid(
    pockets: List<Pocket>,
    shareOfMonth: Map<String, Int>?,
    onPocketClick: (Pocket) -> Unit,
    onNewPocketClick: () -> Unit,
) {
    val gap = MoaTheme.spacing.md
    val density = LocalDensity.current
    // Tallest pocket card seen so far; "+ New Pocket" is sized to match it.
    var cardHeightPx by remember(pockets) { mutableIntStateOf(0) }
    // null = the "+ New Pocket" slot
    val slots: List<Pocket?> = if (shareOfMonth != null) pockets else pockets + null
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        slots.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { pocket ->
                    if (pocket != null) {
                        PocketOverviewCard(
                            pocket = pocket,
                            shareOfMonth = shareOfMonth?.let { it[pocket.id] ?: 0 },
                            onClick = { onPocketClick(pocket) },
                            modifier = Modifier
                                .weight(1f)
                                .onSizeChanged { if (it.height > cardHeightPx) cardHeightPx = it.height },
                        )
                    } else {
                        NewPocketCard(
                            onClick = onNewPocketClick,
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (cardHeightPx > 0) {
                                        Modifier.height(with(density) { cardHeightPx.toDp() })
                                    } else {
                                        Modifier.aspectRatio(1.08f) // before any pocket card is measured
                                    }
                                ),
                        )
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PocketsLoadError(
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

/** The 4 design pockets: 900,000 / 1,120,000 (~80%). */
@Preview(showBackground = true, widthDp = 402, heightDp = 1100)
@Composable
private fun PocketsContentPreview() {
    MoaTheme {
        PocketsContent(
            uiState = PocketsUiState(
                today = previewToday,
                isLoading = false,
                userName = "CAUde",
                pockets = PocketsMockData.pockets,
            ),
            actions = PocketsActions(),
        )
    }
}

/** Same as above plus a pocket with no budget set. */
@Preview(showBackground = true, widthDp = 402, heightDp = 1300)
@Composable
private fun PocketsContentWithNoBudgetPreview() {
    MoaTheme {
        PocketsContent(
            uiState = PocketsUiState(
                today = previewToday,
                isLoading = false,
                userName = "CAUde",
                pockets = PocketsMockData.pockets + PocketsMockData.noBudgetPocket,
            ),
            actions = PocketsActions(),
        )
    }
}

/** Set Budget tapped → the "Choose a pocket" sheet is open (a sheet may not render in a static preview). */
@Preview(showBackground = true, widthDp = 402, heightDp = 1100)
@Composable
private fun PocketsContentPickerOpenPreview() {
    MoaTheme {
        PocketsContent(
            uiState = PocketsUiState(
                today = previewToday,
                isLoading = false,
                userName = "CAUde",
                pockets = PocketsMockData.pockets + PocketsMockData.noBudgetPocket,
                isPickerOpen = true,
            ),
            actions = PocketsActions(),
        )
    }
}

/** "+ Add Pocket" / "+ New Pocket" tapped → the Create New Pocket sheet is open, form empty. */
@Preview(showBackground = true, widthDp = 402, heightDp = 1100)
@Composable
private fun PocketsContentAddPocketOpenPreview() {
    MoaTheme {
        PocketsContent(
            uiState = PocketsUiState(
                today = previewToday,
                isLoading = false,
                userName = "CAUde",
                pockets = PocketsMockData.pockets,
                isAddPocketOpen = true,
            ),
            actions = PocketsActions(),
        )
    }
}

/** A pocket was chosen → the Set budget sheet is open for Food. */
@Preview(showBackground = true, widthDp = 402, heightDp = 1100)
@Composable
private fun PocketsContentEditingPreview() {
    MoaTheme {
        PocketsContent(
            uiState = PocketsUiState(
                today = previewToday,
                isLoading = false,
                userName = "CAUde",
                pockets = PocketsMockData.pockets,
                editingPocket = PocketsMockData.pockets.first(),
            ),
            actions = PocketsActions(),
        )
    }
}

/** "Oct" picked in the header: only what was spent, no budgets or actions. */
@Preview(showBackground = true, widthDp = 402, heightDp = 1100)
@Composable
private fun PocketsPastMonthPreview() {
    val october = YearMonth.of(2026, 10)
    val spent = PocketsMockData.pockets.associate { it.id to it.spent / 2 }
    val total = spent.values.sum()
    MoaTheme {
        PocketsContent(
            uiState = PocketsUiState(
                today = previewToday,
                isLoading = false,
                userName = "CAUde",
                pockets = PocketsMockData.pockets,
                paymentMonths = listOf(YearMonth.from(previewToday), october),
                selectedMonth = october,
                pastSpending = MonthlySpending(
                    month = october,
                    totalSpent = total,
                    transactionCount = 23,
                    spentByPocket = spent,
                    percentOfTotalByPocket = spent.mapValues { (_, s) -> (s * 100 / total).toInt() },
                ),
            ),
            actions = PocketsActions(),
        )
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 700)
@Composable
private fun PocketsEmptyPreview() {
    MoaTheme {
        PocketsContent(
            uiState = PocketsUiState(today = previewToday, isLoading = false, userName = "CAUde"),
            actions = PocketsActions(),
        )
    }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 700)
@Composable
private fun PocketsLoadingPreview() {
    MoaTheme { PocketsContent(uiState = PocketsUiState(today = previewToday), actions = PocketsActions()) }
}

@Preview(showBackground = true, widthDp = 402, heightDp = 700)
@Composable
private fun PocketsErrorPreview() {
    MoaTheme {
        PocketsContent(
            uiState = PocketsUiState(today = previewToday, isLoading = false, loadError = ApiError.Unreachable),
            actions = PocketsActions(),
        )
    }
}
