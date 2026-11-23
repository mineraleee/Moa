package com.example.moa.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class NetworkTransaction(
    val id: String,
    val accountId: String,
    val merchantName: String,
    val amount: Long,
    val type: String,
    val approvedAt: String,
    val pocketId: String? = null,
    val assignedBy: String,
)

@Serializable
data class MoveTransactionRequest(val pocketId: String)
