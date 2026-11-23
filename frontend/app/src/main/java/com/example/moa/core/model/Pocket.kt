package com.example.moa.core.model

enum class PocketCategory(val key: String) {
    FOOD("food"),
    TRANSPORT("transport"),
    SHOPPING("shopping"),
    FUN("fun"),
    CAFE("cafe"),
    OTHERS("others");

    companion object {
//      Unknown keys fall back to [OTHERS]
        fun fromKey(key: String): PocketCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: OTHERS
    }
}

/** A spending pocket with this month's totals. */
data class Pocket(
    val id: String,
    val name: String,
    val category: PocketCategory,
// Monthly budget in KRW; 0 = not set yet.
    val budget: Long,
    val spent: Long,
) {
    val hasBudget: Boolean get() = budget > 0

    /** 0.0 … >1.0 (over budget). 0 when no budget is set. */
    val progress: Float get() = if (budget <= 0) 0f else spent.toFloat() / budget
}
