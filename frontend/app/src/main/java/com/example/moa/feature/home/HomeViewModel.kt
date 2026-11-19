package com.example.moa.feature.home

import androidx.lifecycle.ViewModel
import com.example.moa.core.model.PaymentCard
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.PocketCategory
import com.example.moa.core.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

data class DaySpending(
    val label: String,
    val amount: Long,
    val isFuture: Boolean,
)

data class HomeUiState(
    val userName: String,
    val cards: List<PaymentCard>,
    val selectedCardId: String,
    val monthLabel: String,
    val monthlyBudget: Long,
    val dayOfMonth: Int,
    val daysLeft: Int,
    val pockets: List<Pocket>,
    val week: List<DaySpending>,
    val selectedDayIndex: Int,
    val recentTransactions: List<Transaction>,
) {
    val userInitial: String get() = userName.trim().firstOrNull()?.uppercase() ?: "?"
    val selectedCard: PaymentCard? get() = cards.firstOrNull { it.id == selectedCardId }

    // Monthly summary follows the selected card.
    val spentThisMonth: Long get() = selectedCard?.spentThisMonth ?: 0
    val budgetLeft: Long get() = (monthlyBudget - spentThisMonth).coerceAtLeast(0)
    val budgetProgress: Float get() = if (monthlyBudget <= 0) 0f else spentThisMonth.toFloat() / monthlyBudget
    val dailyAverage: Long get() = if (dayOfMonth <= 0) 0 else spentThisMonth / dayOfMonth
    val weekTotal: Long get() = week.sumOf { it.amount }
}

class HomeViewModel : ViewModel() {

    // TODO: replace the mock with card / pocket / transaction repositories once the API is ready.
    private val _uiState = MutableStateFlow(createMockHomeState(LocalDate.now()))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun onCardSelected(cardId: String) = _uiState.update { it.copy(selectedCardId = cardId) }

    fun onDaySelected(index: Int) = _uiState.update { state ->
        if (state.week.getOrNull(index)?.isFuture == false) state.copy(selectedDayIndex = index) else state
    }
}

internal fun createMockHomeState(today: LocalDate): HomeUiState {
    val todayIndex = today.dayOfWeek.value - 1 // Monday = 0
    val mockDaily = listOf(32_000L, 19_500L, 43_000L, 37_500L, 52_000L, 27_000L, 14_000L)
    val week = DayOfWeek.entries.mapIndexed { index, day ->
        val isFuture = index > todayIndex
        DaySpending(
            label = day.getDisplayName(TextStyle.SHORT, Locale.US),
            amount = if (isFuture) 0 else mockDaily[index],
            isFuture = isFuture,
        )
    }

    return HomeUiState(
        userName = "CAUde",
        cards = listOf(
            PaymentCard(id = "hana", bankName = "Hana Bank", cardLast4 = "1234", spentThisMonth = 1_248_000),
            PaymentCard(id = "shinhan", bankName = "Shinhan Bank", cardLast4 = "5678", spentThisMonth = 432_500),
            PaymentCard(id = "kakao", bankName = "KakaoBank", cardLast4 = "9012", spentThisMonth = 86_000),
        ),
        selectedCardId = "hana",
        monthLabel = today.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US)),
        monthlyBudget = 1_800_000,
        dayOfMonth = today.dayOfMonth,
        daysLeft = today.lengthOfMonth() - today.dayOfMonth,
        pockets = listOf(
            Pocket("food", "Food", PocketCategory.FOOD, spent = 420_000, budget = 500_000),
            Pocket("shopping", "Shopping", PocketCategory.SHOPPING, spent = 310_000, budget = 300_000),
            Pocket("transport", "Transport", PocketCategory.TRANSPORT, spent = 96_000, budget = 200_000),
            Pocket("cafe", "Cafe", PocketCategory.CAFE, spent = 74_000, budget = 120_000),
        ),
        week = week,
        selectedDayIndex = todayIndex,
        recentTransactions = listOf(
            Transaction("t1", "GS25 Gangnam", PocketCategory.FOOD, amount = 4_000, time = "14:05"),
            Transaction("t2", "Subway", PocketCategory.TRANSPORT, amount = 1_500, time = "14:05"),
        ),
    )
}
