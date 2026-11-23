package com.example.moa.core.data.repository

import com.example.moa.core.network.MoaApi
import com.example.moa.core.network.apiCall
import com.example.moa.core.network.model.BankConnectRequest

/** Result of linking a bank: how many card payments were imported. */
data class BankConnection(val newTransactions: Int)

interface BankRepository {
// Link the user's bank with its login ID + password, then import this month's payments
    suspend fun connect(username: String, password: String): Result<BankConnection>

// Pull new payments from the bank now. @return number of new transactions
    suspend fun sync(): Result<Int>
}

class NetworkBankRepository(
    private val api: MoaApi,
    private val auth: AuthRepository,
) : BankRepository {

    override suspend fun connect(username: String, password: String): Result<BankConnection> {
        auth.ensureSignedIn().onFailure { return Result.failure(it) }
        return apiCall {
            val response = api.connectBank(BankConnectRequest(username.trim(), password))
            BankConnection(newTransactions = response.newTransactions)
        }
    }

    override suspend fun sync(): Result<Int> = apiCall { api.sync().newTransactions }
}
