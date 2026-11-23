package com.example.moa.core.model

// A bank card/account the user's spending comes from.
data class PaymentCard(
    val id: String,
    val bankName: String,
//  Last 4 digits; null when the backend doesn't provide the card number.
    val cardLast4: String?,
    val spentThisMonth: Long,
)
