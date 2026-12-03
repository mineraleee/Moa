package com.example.moa.feature.notifications

import com.example.moa.core.model.Pocket
import com.example.moa.core.model.Transaction
import java.time.Instant

/** One in-app notification. Derived from pockets + transactions (see [buildNotifications]). */
sealed interface Notification {
    val id: String
    val timestamp: Instant
    val category: NotificationCategory

    /** Pocket hit 80–99% of its budget. */
    data class BudgetWarning(
        override val id: String,
        override val timestamp: Instant,
        val pocket: Pocket,
    ) : Notification {
        override val category = NotificationCategory.BUDGET
    }

    /** Pocket passed 100% of its budget. */
    data class BudgetOver(
        override val id: String,
        override val timestamp: Instant,
        val pocket: Pocket,
    ) : Notification {
        override val category = NotificationCategory.BUDGET
    }

    /** A new payment was auto-assigned to a pocket. */
    data class NewTransaction(
        override val id: String,
        override val timestamp: Instant,
        val transaction: Transaction,
        /** Null when the pocket no longer exists → shown as "Others". */
        val assignedPocket: Pocket?,
    ) : Notification {
        override val category = NotificationCategory.TRANSACTION
    }
}

enum class NotificationCategory { BUDGET, TRANSACTION }

enum class NotificationFilter { ALL, BUDGET, TRANSACTIONS }

enum class NotificationDateGroup { TODAY, EARLIER }
