package com.example.moa.feature.pockets.detail

import com.example.moa.core.data.repository.TransactionRepository
import com.example.moa.core.model.AssignedBy
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.PocketCategory
import com.example.moa.core.model.Transaction
import java.time.OffsetDateTime
import java.time.ZoneOffset

/** Sample data for the detail `@Preview`s. All dates are in Nov 2026 (Seoul, UTC+9). */
object PocketDetailMockData {
    private fun day(d: Int, hour: Int = 12): OffsetDateTime =
        OffsetDateTime.of(2026, 11, d, hour, 0, 0, 0, ZoneOffset.ofHours(9))

    val food = Pocket("food", "Food", PocketCategory.FOOD, budget = 500_000, spent = 420_000) // 84% → amber
    val shoppingOver = Pocket("shopping", "Shopping", PocketCategory.SHOPPING, budget = 300_000, spent = 310_000) // 105%
    val noBudget = Pocket("fun", "Fun", PocketCategory.FUN, budget = 0, spent = 12_000)

    val allPockets: List<Pocket> = listOf(
        food,
        shoppingOver,
        Pocket("transport", "Transport", PocketCategory.TRANSPORT, budget = 200_000, spent = 96_000),
        Pocket("cafe", "Cafe", PocketCategory.CAFE, budget = 120_000, spent = 74_000),
    )

    /** 5 payments in the Food pocket. */
    val foodTransactions: List<Transaction> = listOf(
        txn("t1", "CU 편의점", 5_500, day(25)),
        txn("t2", "GS25", 12_300, day(24)),
        txn("t3", "투썸플레이스", 8_900, day(23)),
        txn("t4", "맥도날드", 15_000, day(22)),
        txn("t5", "김밥천국", 7_500, day(20)),
    )

    private fun txn(id: String, merchant: String, amount: Long, at: OffsetDateTime, pocketId: String = "food") =
        Transaction(id, "acc_001", merchant, amount, isDebit = true, approvedAt = at, pocketId = pocketId, assignedBy = AssignedBy.KEYWORD)

    /** Edge case: not assigned to any pocket — must NOT show up under Food. */
    val unassigned: Transaction = Transaction(
        "t_unassigned", "acc_001", "Unknown shop", 3_000, true, day(21), pocketId = null, assignedBy = AssignedBy.FALLBACK,
    )
}

/** In-memory [TransactionRepository] that filters by pocket like the backend does. */
class FakeTransactionRepository(
    initial: List<Transaction> = PocketDetailMockData.foodTransactions + PocketDetailMockData.unassigned,
    private val failure: Throwable? = null,
) : TransactionRepository {
    private var transactions = initial

    override suspend fun getTransactions(pocketId: String?): Result<List<Transaction>> =
        failure?.let { Result.failure(it) }
            ?: Result.success(transactions.filter { pocketId == null || it.pocketId == pocketId })

    override suspend fun moveTransaction(transactionId: String, pocketId: String): Result<Unit> {
        transactions = transactions.map { if (it.id == transactionId) it.copy(pocketId = pocketId, assignedBy = AssignedBy.USER) else it }
        return Result.success(Unit)
    }
}
