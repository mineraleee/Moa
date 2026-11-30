package com.example.moa.feature.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.core.data.repository.BankRepository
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Transactions of one day, newest first, with the day's total spending. */
data class TransactionDay(
    /** Null when the backend sent no/invalid date. */
    val date: LocalDate?,
    val transactions: List<Transaction>,
) {
    val totalSpent: Long get() = transactions.filter { it.isDebit }.sumOf { it.amount }
}

data class TransactionsUiState(
    val today: LocalDate = LocalDate.now(SeoulZone),
    /** First load in progress (nothing to show yet). */
    val isLoading: Boolean = true,
    /** Pull-to-refresh in progress. */
    val isRefreshing: Boolean = false,
    /** First load failed → full-screen error with "Try again". */
    val loadError: ApiError? = null,
    /** A refresh / move failed → inline message, data stays visible. */
    val actionError: ApiError? = null,
    /** All transactions (every month), newest first. */
    val transactions: List<Transaction> = emptyList(),
    val pockets: List<Pocket> = emptyList(),
    /** Pocket filter chip; null = "All". */
    val selectedPocketId: String? = null,
    /** Non-null → "Move to pocket" sheet is open for this transaction. */
    val movingTransaction: Transaction? = null,
    val isSaving: Boolean = false,
    private val hasLoaded: Boolean = false,
) {
    val hasData: Boolean get() = hasLoaded

    val pocketsById: Map<String, Pocket> get() = pockets.associateBy { it.id }

    val filteredTransactions: List<Transaction>
        get() = selectedPocketId?.let { id -> transactions.filter { it.pocketId == id } } ?: transactions

    /** Filtered transactions grouped per day (Seoul time): newest day first, unknown dates last. */
    val days: List<TransactionDay>
        get() {
            val days = filteredTransactions
                .groupBy { it.approvedAt?.atZoneSameInstant(SeoulZone)?.toLocalDate() }
                .map { (date, txns) -> TransactionDay(date, txns.sortedByDescending { it.approvedAt }) }
            val (dated, undated) = days.partition { it.date != null }
            return dated.sortedByDescending { it.date } + undated
        }

    fun withData(transactions: List<Transaction>, pockets: List<Pocket>) = copy(
        transactions = transactions,
        pockets = pockets,
        // Drop the filter if its pocket no longer exists.
        selectedPocketId = selectedPocketId?.takeIf { id -> pockets.any { it.id == id } },
        today = LocalDate.now(SeoulZone),
        loadError = null,
        hasLoaded = true,
    )
}

class TransactionsViewModel(
    private val transactionRepository: TransactionRepository = AppContainer.transactionRepository,
    private val pocketRepository: PocketRepository = AppContainer.pocketRepository,
    private val bankRepository: BankRepository = AppContainer.bankRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionsUiState())
    val uiState: StateFlow<TransactionsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    /** Runs each time the screen becomes visible → fresh data. */
    fun onScreenShown() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            val firstLoad = !_uiState.value.hasData
            if (firstLoad) _uiState.update { it.copy(isLoading = true, loadError = null) }
            loadData { state, error ->
                if (firstLoad) state.copy(loadError = error) else state.copy(actionError = error)
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onRetry() {
        loadJob?.cancel()
        _uiState.update { it.copy(loadError = null) }
        onScreenShown()
    }

    /** Pull-to-refresh: ask the backend to sync with the bank, then reload. */
    fun onRefresh() {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, actionError = null) }
            bankRepository.sync().onFailure { e ->
                val error = e.apiError
                // 400 = no bank connected yet: nothing to sync, not an error to show.
                if (!(error is ApiError.Server && error.code == 400)) _uiState.update { it.copy(actionError = error) }
            }
            loadData { state, error -> state.copy(actionError = error) }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun onPocketFilterSelected(pocketId: String?) = _uiState.update { it.copy(selectedPocketId = pocketId) }

    fun onDismissActionError() = _uiState.update { it.copy(actionError = null) }

    // Move a transaction to another pocket

    fun onTransactionClick(transaction: Transaction) =
        _uiState.update { it.copy(movingTransaction = transaction, actionError = null) }

    fun onMoveDismiss() = _uiState.update { if (it.isSaving) it else it.copy(movingTransaction = null) }

    fun onMoveToPocket(pocketId: String) {
        val transaction = _uiState.value.movingTransaction ?: return
        if (transaction.pocketId == pocketId) {
            onMoveDismiss()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            transactionRepository.moveTransaction(transaction.id, pocketId)
                .onSuccess {
                    _uiState.update { it.copy(movingTransaction = null) }
                    loadData { state, error -> state.copy(actionError = error) }
                }
                .onFailure { e -> _uiState.update { it.copy(actionError = e.apiError) } }
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    /** Fetch transactions + pockets (for names/colours) in parallel. */
    private suspend fun loadData(onError: (state: TransactionsUiState, error: ApiError) -> TransactionsUiState) {
        val (transactionsResult, pocketsResult) = coroutineScope {
            val transactions = async { transactionRepository.getTransactions() }
            val pockets = async { pocketRepository.getPockets() }
            transactions.await() to pockets.await()
        }
        val failure = transactionsResult.exceptionOrNull() ?: pocketsResult.exceptionOrNull()
        if (failure != null) {
            _uiState.update { onError(it, failure.apiError) }
            return
        }
        _uiState.update { it.withData(transactionsResult.getOrThrow(), pocketsResult.getOrThrow()) }
    }
}
