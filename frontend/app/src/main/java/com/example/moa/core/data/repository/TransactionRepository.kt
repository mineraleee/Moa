package com.example.moa.core.data.repository

import com.example.moa.core.data.mapper.toDomain
import com.example.moa.core.model.Transaction
import com.example.moa.core.network.MoaApi
import com.example.moa.core.network.apiCall
import com.example.moa.core.network.model.MoveTransactionRequest

interface TransactionRepository {
    /** Newest first. Pass [pocketId] for a single pocket. Includes all months. */
    suspend fun getTransactions(pocketId: String? = null): Result<List<Transaction>>

    /** Move a payment to another pocket; the backend remembers the merchant for next time. */
    suspend fun moveTransaction(transactionId: String, pocketId: String): Result<Unit>
}

class NetworkTransactionRepository(
    private val api: MoaApi,
) : TransactionRepository {

    override suspend fun getTransactions(pocketId: String?): Result<List<Transaction>> =
        apiCall { api.getTransactions(pocketId).map { it.toDomain() } }

    override suspend fun moveTransaction(transactionId: String, pocketId: String): Result<Unit> =
        apiCall { api.moveTransaction(transactionId, MoveTransactionRequest(pocketId)) }
}
