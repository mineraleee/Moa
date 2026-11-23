package com.example.moa.core.data.mapper

import com.example.moa.core.model.AssignedBy
import com.example.moa.core.model.Pocket
import com.example.moa.core.model.PocketCategory
import com.example.moa.core.model.Transaction
import com.example.moa.core.network.model.NetworkPocket
import com.example.moa.core.network.model.NetworkTransaction
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

/** Network DTO → domain model. The UI only ever sees domain models. */

fun NetworkPocket.toDomain() = Pocket(
    id = id,
    name = name,
    category = PocketCategory.fromKey(category),
    budget = budget,
    spent = spent,
)

fun NetworkTransaction.toDomain() = Transaction(
    id = id,
    accountId = accountId,
    merchant = merchantName,
    amount = amount,
    isDebit = type.equals("debit", ignoreCase = true),
    approvedAt = approvedAt.toOffsetDateTimeOrNull(),
    pocketId = pocketId,
    assignedBy = AssignedBy.entries.firstOrNull { it.name == assignedBy } ?: AssignedBy.UNKNOWN,
)

/** "2026-10-28T00:00:00.000+09:00" → OffsetDateTime */
private fun String.toOffsetDateTimeOrNull(): OffsetDateTime? =
    try {
        OffsetDateTime.parse(this)
    } catch (e: DateTimeParseException) {
        null
    }
