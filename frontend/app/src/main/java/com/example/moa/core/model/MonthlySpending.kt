package com.example.moa.core.model

import java.time.YearMonth

/**
 * What was spent in one month, per pocket. Used for past months on the Pockets tab.
 *
 * Has no budget: a pocket only stores today's budget, so an older month's budget is unknown.
 */
data class MonthlySpending(
    val month: YearMonth,
    val totalSpent: Long,
    val transactionCount: Int,
    /** pocketId → spent that month. Pockets with no payments are 0 or missing. */
    val spentByPocket: Map<String, Long>,
    /** pocketId → share of [totalSpent], 0–100. */
    val percentOfTotalByPocket: Map<String, Int>,
)
