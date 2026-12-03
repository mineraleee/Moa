package com.example.moa.feature.notifications

import com.example.moa.core.model.Pocket
import com.example.moa.core.model.Transaction
import com.example.moa.core.util.SeoulZone
import java.time.Instant
import java.time.LocalDate

/** How many recent payments become "new transaction" notifications. */
private const val RECENT_TRANSACTION_COUNT = 30

/**
 * Builds the notification list from data the app already loads (GET /pockets + GET /transactions),
 * newest first. Shared by Home (unread badge) and the Notifications screen.
 *
 * There is no /notifications endpoint yet; when there is, this becomes an offline fallback.
 *
 * Timestamps must be stable between calls (no `Instant.now()`), otherwise a notification would
 * turn unread again after "Mark all read".
 */
fun buildNotifications(
    pockets: List<Pocket>,
    transactions: List<Transaction>,
    today: LocalDate = LocalDate.now(SeoulZone),
): List<Notification> {
    val list = mutableListOf<Notification>()

    // 1. Budget alerts. Pocket totals are this month's, so with no payment time to use,
    //    fall back to the start of the month.
    val monthStart = today.withDayOfMonth(1).atStartOfDay(SeoulZone).toInstant()
    pockets.filter { it.hasBudget }.forEach { pocket ->
        val timestamp = latestTransactionTime(pocket, transactions) ?: monthStart
        when {
            pocket.progress >= 1f -> list += Notification.BudgetOver(
                id = "budget-over-${pocket.id}",
                timestamp = timestamp,
                pocket = pocket,
            )

            pocket.progress >= 0.8f -> list += Notification.BudgetWarning(
                id = "budget-warning-${pocket.id}",
                timestamp = timestamp,
                pocket = pocket,
            )
        }
    }

    // 2. Recent payments (the API returns them newest first).
    val pocketsById = pockets.associateBy { it.id }
    transactions.take(RECENT_TRANSACTION_COUNT).forEach { txn ->
        list += Notification.NewTransaction(
            id = "txn-${txn.id}",
            // Unparsable date → oldest, so it sorts last and never counts as unread.
            timestamp = txn.approvedAt?.toInstant() ?: Instant.EPOCH,
            transaction = txn,
            assignedPocket = txn.pocketId?.let(pocketsById::get),
        )
    }

    return list.sortedByDescending { it.timestamp }
}

private fun latestTransactionTime(pocket: Pocket, transactions: List<Transaction>): Instant? =
    transactions
        .filter { it.pocketId == pocket.id }
        .mapNotNull { it.approvedAt?.toInstant() }
        .maxOrNull()
