package com.example.moa.feature.pockets.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.core.data.repository.PocketRepository
import com.example.moa.core.data.repository.TransactionRepository
import com.example.moa.core.di.AppContainer
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.Transaction
import com.example.moa.core.network.ApiError
import com.example.moa.core.network.apiError
import com.example.moa.core.util.SeoulZone
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class PocketDetailUiState(
    val today: LocalDate = LocalDate.now(SeoulZone),
    /** First load in progress (nothing to show yet). */
    val isLoading: Boolean = true,
    /** Pull-to-refresh in progress. */
    val isRefreshing: Boolean = false,
    /** First load failed → full-screen error with "Try again". */
    val loadError: ApiError? = null,
    /** A refresh / move / budget update failed → inline message, data stays visible. */
    val actionError: ApiError? = null,
    val pocket: Pocket? = null,
    /** Every pocket — needed by the "Move to pocket" sheet. */
    val pockets: List<Pocket> = emptyList(),
    /** This pocket's payments, newest first (every month). */
    val allTransactions: List<Transaction> = emptyList(),
    /** True → the budget dialog is open. */
    val isEditingBudget: Boolean = false,
    /** Non-null → "Move to pocket" sheet is open for this transaction. */
    val movingTransaction: Transaction? = null,
    val isSaving: Boolean = false,
) {
    val hasData: Boolean get() = pocket != null

    val pocketsById: Map<String, Pocket> get() = pockets.associateBy { it.id }

    val monthYearLabel: String get() = today.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US))

    /**
     * Pocket totals are per month, so the list shows this month's payments too
     * (the count then matches what was spent).
     */
    val transactions: List<Transaction>
        get() = allTransactions.filter { txn ->
            txn.approvedAt?.atZoneSameInstant(SeoulZone)?.let {
                it.year == today.year && it.month == today.month
            } == true
        }
}

sealed interface MoveFeedback {
    data class Success(val toPocketName: String) : MoveFeedback
    data object Failure : MoveFeedback
}

class PocketDetailViewModel(
    private val pocketId: String,
    private val pocketRepository: PocketRepository = AppContainer.pocketRepository,
    private val transactionRepository: TransactionRepository = AppContainer.transactionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PocketDetailUiState())
    val uiState: StateFlow<PocketDetailUiState> = _uiState.asStateFlow()

    /** One-off results of "Move to pocket", shown as a snackbar. */
    private val _moveFeedback = MutableSharedFlow<MoveFeedback>()
    val moveFeedback: SharedFlow<MoveFeedback> = _moveFeedback.asSharedFlow()

    private var loadJob: Job? = null

    /** Runs each time the screen becomes visible → fresh data. */
    fun onScreenShown() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            val firstLoad = !_uiState.value.hasData
            if (firstLoad) _uiState.update { it.copy(isLoading = true, loadError = null) }
            loadData(asLoadError = firstLoad)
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
            loadData(asLoadError = false)
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun onDismissActionError() = _uiState.update { it.copy(actionError = null) }

    // ---- Edit budget ----

    fun onEditBudgetClick() = _uiState.update { it.copy(isEditingBudget = true, actionError = null) }

    fun onBudgetDismiss() = _uiState.update { if (it.isSaving) it else it.copy(isEditingBudget = false) }

    fun onBudgetSave(budget: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            pocketRepository.updatePocket(pocketId, budget = budget)
                .onSuccess { updated ->
                    _uiState.update { state ->
                        state.copy(
                            isEditingBudget = false,
                            pocket = updated,
                            pockets = state.pockets.map { if (it.id == updated.id) updated else it },
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(actionError = e.apiError) } }
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    // ---- Move a transaction to another pocket ----

    fun onTransactionClick(transaction: Transaction) =
        _uiState.update { it.copy(movingTransaction = transaction, actionError = null) }

    fun onMoveDismiss() = _uiState.update { if (it.isSaving) it else it.copy(movingTransaction = null) }

    fun onMoveToPocket(toPocketId: String) {
        val transaction = _uiState.value.movingTransaction ?: return
        if (transaction.pocketId == toPocketId) {
            onMoveDismiss()
            return
        }
        viewModelScope.launch {
            val toPocketName = _uiState.value.pockets.firstOrNull { it.id == toPocketId }?.name.orEmpty()
            _uiState.update { it.copy(isSaving = true) }
            transactionRepository.moveTransaction(transaction.id, toPocketId)
                .onSuccess {
                    _uiState.update { it.copy(movingTransaction = null) }
                    _moveFeedback.emit(MoveFeedback.Success(toPocketName))
                    // Pocket totals change on the server → reload.
                    loadData(asLoadError = false)
                }
                .onFailure {
                    // The snackbar replaces the inline error for moves.
                    _uiState.update { it.copy(movingTransaction = null) }
                    _moveFeedback.emit(MoveFeedback.Failure)
                }
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    // ---- Loading ----

    /** Pockets + this pocket's transactions, in parallel. */
    private suspend fun loadData(asLoadError: Boolean) {
        val (pocketsResult, transactionsResult) = coroutineScope {
            val pockets = async { pocketRepository.getPockets() }
            val transactions = async { transactionRepository.getTransactions(pocketId) }
            pockets.await() to transactions.await()
        }
        val failure = pocketsResult.exceptionOrNull() ?: transactionsResult.exceptionOrNull()
        val pockets = pocketsResult.getOrNull()
        val pocket = pockets?.firstOrNull { it.id == pocketId }
        val error = when {
            failure != null -> failure.apiError
            pocket == null -> ApiError.Server(404, null) // pocket no longer exists
            else -> null
        }
        if (error != null) {
            _uiState.update { if (asLoadError) it.copy(loadError = error) else it.copy(actionError = error) }
            return
        }
        _uiState.update {
            it.copy(
                today = LocalDate.now(SeoulZone),
                pocket = pocket,
                pockets = pockets.orEmpty(),
                allTransactions = transactionsResult.getOrThrow(),
                loadError = null,
            )
        }
    }
}
