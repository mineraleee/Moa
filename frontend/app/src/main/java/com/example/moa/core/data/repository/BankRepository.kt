package com.example.moa.core.data.repository

import com.example.moa.core.data.mapper.toDomain
import com.example.moa.core.model.Bank
import com.example.moa.core.model.BankAccount
import com.example.moa.core.network.MoaApi
import com.example.moa.core.network.apiCall
import com.example.moa.core.network.model.BankConnectRequest

/** Result of connecting a bank login **/
data class BankConnection(val account: BankAccount, val newTransactions: Int)

interface BankRepository {
    /** Banks for the Connect Bank picker (GET /banks). */
    suspend fun getBanks(): Result<List<Bank>>

    /** Connect one account/card at [bankCode] with its bank login, then import this month's payments. */
    suspend fun connect(bankCode: String, username: String, password: String): Result<BankConnection>

    /** The user's connected accounts and cards. */
    suspend fun getAccounts(): Result<List<BankAccount>>

    /** Stop syncing one account. Its already-imported payments stay. */
    suspend fun disconnect(accountId: String): Result<Unit>

    /** Pull new payments from the bank now. @return number of new transactions. */
    suspend fun sync(): Result<Int>
}

class NetworkBankRepository(
    private val api: MoaApi,
) : BankRepository {

    override suspend fun getBanks(): Result<List<Bank>> =
        apiCall { api.getBanks().map { it.toDomain() } }

    override suspend fun connect(bankCode: String, username: String, password: String): Result<BankConnection> =
        apiCall {
            val response = api.connectBank(BankConnectRequest(bankCode, username.trim(), password))
            BankConnection(account = response.account.toDomain(), newTransactions = response.newTransactions)
        }

    override suspend fun getAccounts(): Result<List<BankAccount>> =
        apiCall { api.getBankAccounts().map { it.toDomain() } }

    override suspend fun disconnect(accountId: String): Result<Unit> =
        apiCall { api.disconnectBankAccount(accountId) }

    override suspend fun sync(): Result<Int> = apiCall { api.sync().newTransactions }
}
