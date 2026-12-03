package com.example.moa.feature.pockets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.core.data.repository.PocketRepository
import com.example.moa.core.data.repository.TransactionRepository
import com.example.moa.core.di.AppContainer
import com.example.moa.core.model.MonthlySpending
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.PocketCategory
import com.example.moa.core.network.ApiError
import com.example.moa.core.network.apiError
import com.example.moa.core.util.SeoulZone
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

data class PocketsUiState(
    val today: LocalDate = LocalDate.now(SeoulZone),
    /** First load in progress (nothing to show yet). */
    val isLoading: Boolean = true,
    /** Pull-to-refresh in progress. */
    val isRefreshing: Boolean = false,
    /** First load failed → full-screen error with "Try again". */
    val loadError: ApiError? = null,
    /** A refresh failed → inline message, data stays visible. */
    val actionError: ApiError? = null,
    val userName: String? = null,
    /** Pockets with THIS month's spent and today's budget (GET /pockets). */
    val pockets: List<Pocket> = emptyList(),
    /** Months that have payments, newest first (from GET /transactions). */
    val paymentMonths: List<YearMonth> = emptyList(),
    /** Month picked in the header; null = this month. */
    val selectedMonth: YearMonth? = null,
    /** What was spent in [selectedMonth] when it is a past month (GET /summary?month=…). */
    val pastSpending: MonthlySpending? = null,
    /** A past month's numbers are loading. */
    val isLoadingMonth: Boolean = false,
    /** True → the "Choose a pocket" picker sheet is open. */
    val isPickerOpen: Boolean = false,
    /** Non-null → the Set budget sheet is open for this pocket. */
    val editingPocket: Pocket? = null,
    val isSavingBudget: Boolean = false,
    val saveBudgetError: ApiError? = null,
    /** True → the "Create New Pocket" sheet is open. */
    val isAddPocketOpen: Boolean = false,
    val isCreatingPocket: Boolean = false,
    val createPocketError: ApiError? = null,
) {
    val hasData: Boolean get() = pockets.isNotEmpty()

    val userInitial: String get() = userName?.trim()?.firstOrNull()?.uppercase() ?: "M"

    val currentMonth: YearMonth get() = YearMonth.from(today)

    val shownMonth: YearMonth get() = selectedMonth ?: currentMonth

    /**
     * True → a past month is shown: only what was spent. Budgets are hidden because a pocket only
     * stores today's budget, and Set Budget / Add Pocket only make sense for this month.
     */
    val isPastMonth: Boolean get() = shownMonth != currentMonth

    /** Months for the header picker, newest first. This month is always there. */
    val months: List<YearMonth> get() = (paymentMonths + currentMonth).distinct().sortedDescending()

    /** "November 2026" */
    val monthYearLabel: String get() = shownMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US))

    /** "Nov", or "Nov 2025" for another year. */
    val monthShortLabel: String get() = shortMonthLabel(shownMonth, currentMonth)

    /** Pockets to draw: this month's as is; for a past month, that month's spent (0 if nothing). */
    val shownPockets: List<Pocket>
        get() {
            if (!isPastMonth) return pockets
            val spentByPocket = pastSpending?.spentByPocket.orEmpty()
            return pockets.map { it.copy(spent = spentByPocket[it.id] ?: 0) }
        }

    /** pocketId → share of the past month's spending (0–100). Empty for this month. */
    val shareOfMonth: Map<String, Int>
        get() = if (isPastMonth) pastSpending?.percentOfTotalByPocket.orEmpty() else emptyMap()

    // ---- Summary over all pockets ----
    val totalBudget: Long get() = pockets.sumOf { it.budget }
    val totalSpent: Long
        get() = if (isPastMonth) pastSpending?.totalSpent ?: 0 else pockets.sumOf { it.spent }
    val pastPaymentCount: Int get() = pastSpending?.transactionCount ?: 0
    val hasBudget: Boolean get() = totalBudget > 0
    val remaining: Long get() = (totalBudget - totalSpent).coerceAtLeast(0)
    val overBy: Long get() = (totalSpent - totalBudget).coerceAtLeast(0)
    val progress: Float get() = if (totalBudget <= 0) 0f else totalSpent.toFloat() / totalBudget
    val percentUsed: Int get() = (progress * 100).toInt()
}

/** "Nov" in [currentMonth]'s year, "Nov 2025" otherwise. */
internal fun shortMonthLabel(month: YearMonth, currentMonth: YearMonth): String =
    month.format(DateTimeFormatter.ofPattern(if (month.year == currentMonth.year) "MMM" else "MMM yyyy", Locale.US))

class PocketsViewModel(
    private val pocketRepository: PocketRepository = AppContainer.pocketRepository,
    private val transactionRepository: TransactionRepository = AppContainer.transactionRepository,
    userName: String? = AppContainer.authRepository.currentUser?.name?.takeIf { it.isNotBlank() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(PocketsUiState(userName = userName))
    val uiState: StateFlow<PocketsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var monthJob: Job? = null

    /** Runs each time the tab becomes visible → fresh data. */
    fun onScreenShown() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            val firstLoad = !_uiState.value.hasData
            if (firstLoad) _uiState.update { it.copy(isLoading = true, loadError = null) }
            loadAll(asLoadError = firstLoad)
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onRetry() {
        loadJob?.cancel()
        _uiState.update { it.copy(loadError = null) }
        onScreenShown()
    }

    fun onRefresh() {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, actionError = null) }
            loadAll(asLoadError = false)
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun onDismissActionError() = _uiState.update { it.copy(actionError = null) }

    // ---- Month picker ----

    fun onMonthSelected(month: YearMonth) {
        val state = _uiState.value
        if (month == state.shownMonth) return
        monthJob?.cancel()
        if (month == state.currentMonth) {
            _uiState.update { it.copy(selectedMonth = null, pastSpending = null, isLoadingMonth = false) }
            return
        }
        val previousMonth = state.selectedMonth
        val previousSpending = state.pastSpending
        _uiState.update {
            it.copy(selectedMonth = month, pastSpending = null, isLoadingMonth = true, actionError = null)
        }
        monthJob = viewModelScope.launch {
            pocketRepository.getMonthlySpending(month)
                .onSuccess { spending -> _uiState.update { it.copy(pastSpending = spending, isLoadingMonth = false) } }
                .onFailure { e ->
                    // Go back to the month that was showing, with its numbers.
                    _uiState.update {
                        it.copy(
                            selectedMonth = previousMonth,
                            pastSpending = previousSpending,
                            isLoadingMonth = false,
                            actionError = e.apiError,
                        )
                    }
                }
        }
    }

    // ---- Add pocket ----

    fun openAddPocket() = _uiState.update { it.copy(isAddPocketOpen = true, createPocketError = null) }

    fun closeAddPocket() = _uiState.update {
        if (it.isCreatingPocket) it else it.copy(isAddPocketOpen = false, createPocketError = null)
    }

    fun createPocket(name: String, budget: Long) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || _uiState.value.isCreatingPocket) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingPocket = true, createPocketError = null) }
            // The backend needs a category but the UI hides it: custom pockets are "others".
            // Backup for the UI's digits-only field: never send a negative budget.
            pocketRepository.createPocket(trimmed, budget.coerceAtLeast(0), PocketCategory.OTHERS)
                .onSuccess { created ->
                    _uiState.update {
                        // Show the new pocket right away, then reload for the server's numbers.
                        it.copy(isCreatingPocket = false, isAddPocketOpen = false, pockets = it.pockets + created)
                    }
                    loadPockets(asLoadError = false)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isCreatingPocket = false, createPocketError = e.apiError) }
                }
        }
    }

    // ---- Set budget: pick a pocket → edit its budget ----

    fun openPicker() = _uiState.update { it.copy(isPickerOpen = true, actionError = null) }

    fun closePicker() = _uiState.update { it.copy(isPickerOpen = false) }

    fun onPocketSelected(pocket: Pocket) =
        _uiState.update { it.copy(isPickerOpen = false, editingPocket = pocket, saveBudgetError = null) }

    fun closeEditor() = _uiState.update {
        if (it.isSavingBudget) it else it.copy(editingPocket = null, saveBudgetError = null)
    }

    fun saveBudget(newBudget: Long) {
        val pocket = _uiState.value.editingPocket ?: return
        if (_uiState.value.isSavingBudget) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingBudget = true, saveBudgetError = null) }
            pocketRepository.updatePocket(pocket.id, budget = newBudget)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            isSavingBudget = false,
                            editingPocket = null,
                            // Show the new budget right away, then reload for the server's numbers.
                            pockets = state.pockets.map { if (it.id == updated.id) updated else it },
                        )
                    }
                    loadPockets(asLoadError = false)
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isSavingBudget = false, saveBudgetError = e.apiError) }
                }
        }
    }

    /** Pockets + the months that have payments + (if a past month is picked) that month's spending. */
    private suspend fun loadAll(asLoadError: Boolean): Unit = coroutineScope {
        val months = async { loadPaymentMonths() }
        val pastMonth = _uiState.value.let { state -> state.selectedMonth?.takeIf { state.isPastMonth } }
        val past = pastMonth?.let { month -> async { pocketRepository.getMonthlySpending(month) } }

        loadPockets(asLoadError)
        months.await()?.let { list -> _uiState.update { it.copy(paymentMonths = list) } }
        past?.await()
            ?.onSuccess { spending ->
                // Ignore it if another month was picked meanwhile.
                _uiState.update { if (it.selectedMonth == spending.month) it.copy(pastSpending = spending) else it }
            }
            ?.onFailure { e -> _uiState.update { it.copy(actionError = e.apiError) } }
    }

    /** Months with at least one payment, newest first; null if the call failed (keep the old list). */
    private suspend fun loadPaymentMonths(): List<YearMonth>? =
        transactionRepository.getTransactions().getOrNull()
            ?.filter { it.isDebit }
            ?.mapNotNull { txn -> txn.approvedAt?.atZoneSameInstant(SeoulZone)?.let(YearMonth::from) }
            ?.distinct()
            ?.sortedDescending()

    private suspend fun loadPockets(asLoadError: Boolean) {
        pocketRepository.getPockets()
            .onSuccess { pockets ->
                _uiState.update {
                    it.copy(today = LocalDate.now(SeoulZone), pockets = pockets, loadError = null)
                }
            }
            .onFailure { e ->
                val error = e.apiError
                _uiState.update { if (asLoadError) it.copy(loadError = error) else it.copy(actionError = error) }
            }
    }
}
