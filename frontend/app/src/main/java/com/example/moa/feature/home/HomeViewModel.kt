package com.example.moa.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moa.core.data.NotificationReadStore
import com.example.moa.core.data.repository.AuthRepository
import com.example.moa.core.data.repository.BankRepository
import com.example.moa.core.data.repository.PocketRepository
import com.example.moa.core.data.repository.TransactionRepository
import com.example.moa.core.di.AppContainer
import com.example.moa.core.model.BankAccount
import com.example.moa.core.model.PaymentCard
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.Transaction
import com.example.moa.core.network.ApiError
import com.example.moa.core.network.apiError
import com.example.moa.core.util.SeoulZone
import com.example.moa.feature.notifications.buildNotifications
import com.example.moa.feature.notifications.isUnread
import com.example.moa.core.push.PushEvents
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

data class DaySpending(
    val label: String,
    val amount: Long,
    /** Days after today: drawn as an empty dashed bar. */
    val isFuture: Boolean,
)

data class HomeUiState(
    val today: LocalDate = LocalDate.now(SeoulZone),
    /** First load in progress (nothing to show yet). */
    val isLoading: Boolean = true,
    /** Pull-to-refresh in progress. */
    val isRefreshing: Boolean = false,
    /** First load failed → full-screen error with "Try again". */
    val loadError: ApiError? = null,
    /** A refresh / move / budget update failed → inline message, data stays visible. */
    val actionError: ApiError? = null,
    val userName: String? = null,
    val pockets: List<Pocket> = emptyList(),
    /** All transactions, newest first (every month). */
    val transactions: List<Transaction> = emptyList(),
    /** Connected accounts/cards (GET /bank/accounts) → "My Cards". */
    val bankAccounts: List<BankAccount> = emptyList(),
    val selectedCardId: String? = null,
    val selectedDayIndex: Int = today.dayOfWeek.value - 1,
    /** Non-null → "Move to pocket" sheet is open for this transaction. */
    val movingTransaction: Transaction? = null,
    val isSaving: Boolean = false,
) {
    val hasData: Boolean get() = pockets.isNotEmpty() || transactions.isNotEmpty()

    val userInitial: String get() = userName?.trim()?.firstOrNull()?.uppercase() ?: "M"

    val pocketsById: Map<String, Pocket> get() = pockets.associateBy { it.id }

    val monthLabel: String get() = today.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US))

    // ---- Monthly summary (all pockets) ----
    val monthlyBudget: Long get() = pockets.sumOf { it.budget }
    val spentThisMonth: Long get() = pockets.sumOf { it.spent }
    val hasBudget: Boolean get() = monthlyBudget > 0
    val budgetLeft: Long get() = (monthlyBudget - spentThisMonth).coerceAtLeast(0)
    val budgetProgress: Float get() = if (monthlyBudget <= 0) 0f else spentThisMonth.toFloat() / monthlyBudget
    val dailyAverage: Long get() = spentThisMonth / today.dayOfMonth
    val daysLeft: Int get() = today.lengthOfMonth() - today.dayOfMonth

    private val thisMonthDebits: List<Transaction>
        get() = transactions.filter { txn ->
            txn.isDebit && txn.approvedAt?.atZoneSameInstant(SeoulZone)?.let {
                it.year == today.year && it.month == today.month
            } == true
        }

    /** One card per connected account, with what was spent on it this month. */
    val cards: List<PaymentCard>
        get() {
            val spentByAccount = thisMonthDebits.groupBy { it.accountId }.mapValues { (_, txns) -> txns.sumOf { it.amount } }
            return bankAccounts.map { account ->
                PaymentCard(
                    id = account.id,
                    bankName = account.bankNameEn,
                    cardLast4 = account.last4.takeIf { it.isNotBlank() },
                    spentThisMonth = spentByAccount[account.id] ?: 0,
                )
            }
        }

    // ---- This week (Mon–Sun) ----
    val week: List<DaySpending>
        get() {
            val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val byDate = transactions
                .filter { it.isDebit }
                .groupBy { it.approvedAt?.atZoneSameInstant(SeoulZone)?.toLocalDate() }
            return (0L until 7L).map { offset ->
                val date = monday.plusDays(offset)
                DaySpending(
                    label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US),
                    amount = byDate[date].orEmpty().sumOf { it.amount },
                    isFuture = date.isAfter(today),
                )
            }
        }

    val weekTotal: Long get() = week.sumOf { it.amount }

    val recentTransactions: List<Transaction> get() = transactions.take(RECENT_COUNT)

    companion object {
        const val RECENT_COUNT = 5
    }
}

class HomeViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository,
    private val bankRepository: BankRepository = AppContainer.bankRepository,
    private val pocketRepository: PocketRepository = AppContainer.pocketRepository,
    private val transactionRepository: TransactionRepository = AppContainer.transactionRepository,
    notificationReadStore: NotificationReadStore = AppContainer.notificationReadStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(userName = authRepository.currentUser?.name?.takeIf { it.isNotBlank() }))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /** Badge on the bell: notifications (built from the data Home already loads) newer than the last read time. */
    val unreadNotificationCount: StateFlow<Int> = combine(
        notificationReadStore.lastReadFlow,
        _uiState.map { Triple(it.pockets, it.transactions, it.today) }.distinctUntilChanged(),
    ) { lastRead, (pockets, transactions, today) ->
        buildNotifications(pockets, transactions, today).count { it.isUnread(lastRead) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private var loadJob: Job? = null

    init {
        // A push arrived while the app is open (new payment / budget alert): reload quietly so the
        // new transaction and the bell's unread badge show up without leaving Home.
        viewModelScope.launch {
            PushEvents.received.collect {
                // A load already running may have started before the backend saved the new payment:
                // let it finish, then load once more.
                loadJob?.join()
                onScreenShown()
            }
        }
    }

    /** First load, or a quiet reload when Home is shown again / the app comes back / a push arrives. */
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

    fun onRefresh() {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, actionError = null) }
            bankRepository.sync().onFailure { e ->
                val error = e.apiError
                // 400 "Bank is not connected yet" is expected before connecting — not an error to show.
                if (!(error is ApiError.Server && error.code == 400)) {
                    _uiState.update { it.copy(actionError = error) }
                }
            }
            loadData { state, error -> state.copy(actionError = error) }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun onCardSelected(cardId: String) = _uiState.update { it.copy(selectedCardId = cardId) }

    fun onDaySelected(index: Int) = _uiState.update { state ->
        if (state.week.getOrNull(index)?.isFuture == false) state.copy(selectedDayIndex = index) else state
    }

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
                    // Pocket totals change on the server → reload everything.
                    loadData { state, error -> state.copy(actionError = error) }
                }
                .onFailure { e -> _uiState.update { it.copy(actionError = e.apiError) } }
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    // Setting a pocket's budget moved to Pocket Detail (tapping a pocket on Home navigates there).

//    Fetch pockets + transactions + connected accounts in parallel
    private suspend fun loadData(onError: (state: HomeUiState, error: ApiError) -> HomeUiState) {
        val (pocketsResult, transactionsResult, accountsResult) = coroutineScope {
            val pockets = async { pocketRepository.getPockets() }
            val transactions = async { transactionRepository.getTransactions() }
            val accounts = async { bankRepository.getAccounts() }
            Triple(pockets.await(), transactions.await(), accounts.await())
        }
        val failure = pocketsResult.exceptionOrNull() ?: transactionsResult.exceptionOrNull()
        if (failure != null) {
            _uiState.update { onError(it, failure.apiError) }
            return
        }
        _uiState.update { state ->
            // Accounts are only needed for "My Cards": if that call fails, keep the previous list.
            val accounts = accountsResult.getOrNull() ?: state.bankAccounts
            val cardIds = accounts.map { it.id }.toSet()
            state.copy(
                today = LocalDate.now(SeoulZone),
                pockets = pocketsResult.getOrThrow(),
                transactions = transactionsResult.getOrThrow(),
                bankAccounts = accounts,
                loadError = null,
                selectedCardId = state.selectedCardId?.takeIf { it in cardIds } ?: accounts.firstOrNull()?.id,
            )
        }
    }
}
