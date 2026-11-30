package com.example.moa.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class NetworkProfileSummary(
    val pockets: Int,
    val transactions: Int,
    val bankAccounts: Int,
)

//GET /me/profile
@Serializable
data class NetworkProfile(
    val user: NetworkUser,
    val summary: NetworkProfileSummary,
    val bankAccounts: List<NetworkBankAccount>,
)
