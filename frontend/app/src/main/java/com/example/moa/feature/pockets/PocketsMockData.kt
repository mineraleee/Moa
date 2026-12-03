package com.example.moa.feature.pockets

import com.example.moa.core.data.repository.PocketRepository
import com.example.moa.core.model.MonthlySpending
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.PocketCategory
import java.time.YearMonth

/** Sample pockets for `@Preview`s and for running the tab before the backend is reachable. */
object PocketsMockData {
    val pockets: List<Pocket> = listOf(
        Pocket("food", "Food", PocketCategory.FOOD, budget = 500_000, spent = 420_000), // 84% → amber
        Pocket("shopping", "Shopping", PocketCategory.SHOPPING, budget = 300_000, spent = 310_000), // 105% → red
        Pocket("transport", "Transport", PocketCategory.TRANSPORT, budget = 200_000, spent = 96_000), // 48% → green
        Pocket("cafe", "Cafe", PocketCategory.CAFE, budget = 120_000, spent = 74_000), // 62% → green
    )

    /** Edge case: a pocket whose budget hasn't been set yet. */
    val noBudgetPocket = Pocket("fun", "Fun", PocketCategory.FUN, budget = 0, spent = 0)
}

/** In-memory [PocketRepository]: pass it to [PocketsViewModel] to run the screen without a backend. */
class FakePocketRepository(
    initial: List<Pocket> = PocketsMockData.pockets + PocketsMockData.noBudgetPocket,
    private val failure: Throwable? = null,
) : PocketRepository {
    private var pockets = initial

    override suspend fun getPockets(): Result<List<Pocket>> =
        failure?.let { Result.failure(it) } ?: Result.success(pockets)

    override suspend fun createPocket(name: String, budget: Long, category: PocketCategory): Result<Pocket> {
        val pocket = Pocket("fake_${pockets.size}", name, category, budget, spent = 0)
        pockets = pockets + pocket
        return Result.success(pocket)
    }

    override suspend fun updatePocket(pocketId: String, name: String?, budget: Long?): Result<Pocket> {
        val current = pockets.first { it.id == pocketId }
        val updated = current.copy(name = name ?: current.name, budget = budget ?: current.budget)
        pockets = pockets.map { if (it.id == pocketId) updated else it }
        return Result.success(updated)
    }

    /** Past months: 60% of today's numbers, so the month picker shows something different. */
    override suspend fun getMonthlySpending(month: YearMonth): Result<MonthlySpending> {
        failure?.let { return Result.failure(it) }
        val spent = pockets.associate { it.id to it.spent * 6 / 10 }
        val total = spent.values.sum()
        return Result.success(
            MonthlySpending(
                month = month,
                totalSpent = total,
                transactionCount = pockets.size * 3,
                spentByPocket = spent,
                percentOfTotalByPocket = spent.mapValues { (_, s) -> if (total == 0L) 0 else (s * 100 / total).toInt() },
            )
        )
    }
}
