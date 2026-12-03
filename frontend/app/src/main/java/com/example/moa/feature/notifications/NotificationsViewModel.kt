package com.example.moa.feature.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.core.data.NotificationReadStore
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
import java.time.Instant
import java.time.LocalDate

data class NotificationsUiState(
    val today: LocalDate = LocalDate.now(SeoulZone),
    /** First load in progress (nothing to show yet). */
    val isLoading: Boolean = true,
    /** Pull-to-refresh in progress. */
    val isRefreshing: Boolean = false,
    /** First load failed → full-screen error with "Try again". */
    val loadError: ApiError? = null,
    /** A refresh / move failed → inline message, data stays visible. */
    val actionError: ApiError? = null,
    val filter: NotificationFilter = NotificationFilter.ALL,
    val allNotifications: List<Notification> = emptyList(),
    /** Every pocket — needed by the "Move to pocket" sheet. */
    val pockets: List<Pocket> = emptyList(),
    /** Notifications newer than this are unread. */
    val lastReadTimestamp: Instant = Instant.EPOCH,
    /** Non-null → "Move to pocket" sheet is open for this transaction. */
    val movingTransaction: Transaction? = null,
    val isSaving: Boolean = false,
    /** True once data has loaded at least once. */
    val hasData: Boolean = false,
) {
    val filteredNotifications: List<Notification>
        get() = when (filter) {
            NotificationFilter.ALL -> allNotifications
            NotificationFilter.BUDGET -> allNotifications.filter { it.category == NotificationCategory.BUDGET }
            NotificationFilter.TRANSACTIONS -> allNotifications.filter { it.category == NotificationCategory.TRANSACTION }
        }

    /** "TODAY" first, then "EARLIER" (the list is already newest first). */
    val groupedNotifications: Map<NotificationDateGroup, List<Notification>>
        get() {
            val todayStart = today.atStartOfDay(SeoulZone).toInstant()
            return filteredNotifications.groupBy {
                if (it.timestamp >= todayStart) NotificationDateGroup.TODAY else NotificationDateGroup.EARLIER
            }
        }

    val unreadCount: Int get() = allNotifications.count { it.isUnread(lastReadTimestamp) }
}

fun Notification.isUnread(lastRead: Instant): Boolean = timestamp > lastRead

class NotificationsViewModel(
    private val pocketRepository: PocketRepository = AppContainer.pocketRepository,
    private val transactionRepository: TransactionRepository = AppContainer.transactionRepository,
    private val readStore: NotificationReadStore = AppContainer.notificationReadStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState(lastReadTimestamp = readStore.lastReadFlow.value))
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            readStore.lastReadFlow.collect { lastRead -> _uiState.update { it.copy(lastReadTimestamp = lastRead) } }
        }
    }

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

    fun onFilterChange(filter: NotificationFilter) = _uiState.update { it.copy(filter = filter) }

    fun onMarkAllRead() = readStore.markAllRead()

    // ---- Move a transaction to another pocket ----

    fun onMoveClick(transaction: Transaction) =
        _uiState.update { it.copy(movingTransaction = transaction, actionError = null) }

    fun onMoveDismiss() = _uiState.update { if (it.isSaving) it else it.copy(movingTransaction = null) }

    fun onMoveToPocket(toPocketId: String) {
        val transaction = _uiState.value.movingTransaction ?: return
        if (transaction.pocketId == toPocketId) {
            onMoveDismiss()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            transactionRepository.moveTransaction(transaction.id, toPocketId)
                .onSuccess {
                    _uiState.update { it.copy(movingTransaction = null) }
                    // Pocket totals (and so budget alerts) change on the server → reload.
                    loadData(asLoadError = false)
                }
                .onFailure { e -> _uiState.update { it.copy(actionError = e.apiError) } }
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    // ---- Loading ----

    /** Pockets + all transactions, in parallel, turned into notifications. */
    private suspend fun loadData(asLoadError: Boolean) {
        val (pocketsResult, transactionsResult) = coroutineScope {
            val pockets = async { pocketRepository.getPockets() }
            val transactions = async { transactionRepository.getTransactions() }
            pockets.await() to transactions.await()
        }
        val failure = pocketsResult.exceptionOrNull() ?: transactionsResult.exceptionOrNull()
        if (failure != null) {
            _uiState.update {
                if (asLoadError) it.copy(loadError = failure.apiError) else it.copy(actionError = failure.apiError)
            }
            return
        }
        val pockets = pocketsResult.getOrThrow()
        val today = LocalDate.now(SeoulZone)
        _uiState.update {
            it.copy(
                today = today,
                pockets = pockets,
                allNotifications = buildNotifications(pockets, transactionsResult.getOrThrow(), today),
                loadError = null,
                hasData = true,
            )
        }
    }
}
