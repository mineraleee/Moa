package com.example.moa.core.network.model

import kotlinx.serialization.Serializable

/** GET /banks — a bank the user can pick on Connect Bank. */
@Serializable
data class NetworkBank(
    val code: String,
    val name: String,
    val nameEn: String,
)

/** One connected account or card (GET /bank/accounts, /me/profile, /bank/connect). */
@Serializable
data class NetworkBankAccount(
    val id: String,
    val bankCode: String,
    val bankName: String,
    val bankNameEn: String,
    /** "bank_account" | "card" */
    val type: String,
    val name: String,
    val accountNumber: String,
    val last4: String,
    val needsReconnect: Boolean = false,
)

/** One login = one account (or card) at one bank. */
@Serializable
data class BankConnectRequest(val bankCode: String, val username: String, val password: String)

@Serializable
data class BankConnectResponse(
    val connected: Boolean,
    val account: NetworkBankAccount,
    val newTransactions: Int,
)

@Serializable
data class SyncResponse(val newTransactions: Int)
