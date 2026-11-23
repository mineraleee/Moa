package com.example.moa.core.model

import java.time.OffsetDateTime

enum class AssignedBy {
    /** A rule learned from an earlier user correction. */
    USER_RULE,
    /** Merchant name matched a keyword list. */
    KEYWORD,
    /** Nothing matched → "Others". */
    FALLBACK,
    /** The user moved it manually. */
    USER,
    UNKNOWN,
}

/** A card payment imported from the bank. */
data class Transaction(
    val id: String,
    val accountId: String,
    val merchant: String,
    val amount: Long,
    val isDebit: Boolean,
//    Null if the backend sent an unparsable date.
    val approvedAt: OffsetDateTime?,
    val pocketId: String?,
    val assignedBy: AssignedBy,
)
