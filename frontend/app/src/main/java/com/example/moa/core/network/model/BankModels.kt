package com.example.moa.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class BankConnectRequest(val username: String, val password: String)

@Serializable
data class BankConnectResponse(val connected: Boolean, val newTransactions: Int)

@Serializable
data class SyncResponse(val newTransactions: Int)
