package com.example.moa.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class NetworkPocket(
    val id: String,
    val name: String,
    val category: String,
    val budget: Long,
    val spent: Long,
    val percentUsed: Int,
    val month: String,
)

@Serializable
data class CreatePocketRequest(
    val name: String,
    val budget: Long = 0,
    val category: String = "others",
)

/** Only non-null fields are sent (see NetworkModule.json `explicitNulls = false`). */
@Serializable
data class UpdatePocketRequest(
    val name: String? = null,
    val budget: Long? = null,
)
