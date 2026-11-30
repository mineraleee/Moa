package com.example.moa.core.model

/** The logged-in Moa user. */
data class User(
    val uid: String,
    val name: String,
    val email: String,
) {
    val initial: String get() = name.trim().firstOrNull()?.uppercase() ?: "?"
}

/** Everything the Profile page shows (GET /me/profile). */
data class UserProfile(
    val user: User,
    /** summary.pockets — number of pockets. */
    val pocketCount: Int,
    /** summary.transactions — number of imported transactions. */
    val transactionCount: Int,
    /** summary.bankAccounts — number of connected accounts/cards ("Bank Linked"). */
    val bankAccountCount: Int,
    val bankAccounts: List<BankAccount>,
) {
    val name: String get() = user.name
    val email: String get() = user.email
    val initial: String get() = user.initial
}

enum class BankAccountType { BANK_ACCOUNT, CARD }

/** One connected bank account or card (one bank login = one account). */
data class BankAccount(
    /** Same as [Transaction.accountId]. */
    val id: String,
    val bankCode: String,
    val bankName: String,
    val bankNameEn: String,
    val type: BankAccountType,
    /** Bank's product name, e.g. "KB Check Card". */
    val name: String,
    /** e.g. "110-123-456789"; card numbers come masked ("4518-****-****-5678"). */
    val accountNumber: String,
    val last4: String,
    /** The bank stopped accepting its token → the user must connect it again. */
    val needsReconnect: Boolean,
)
