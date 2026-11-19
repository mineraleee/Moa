package com.example.moa.core.model

enum class PocketCategory { FOOD, SHOPPING, TRANSPORT, CAFE }

data class Pocket(
    val id: String,
    val name: String,
    val category: PocketCategory,
    val spent: Long,
    val budget: Long,
) {
    val progress: Float get() = if (budget <= 0) 0f else spent.toFloat() / budget
}

/** A card linked through the user's bank. */
data class PaymentCard(
    val id: String,
    val bankName: String,
    val cardLast4: String,
    val spentThisMonth: Long,
)

data class Transaction(
    val id: String,
    val merchant: String,
    val category: PocketCategory,
    val amount: Long,
    val time: String,
)
