package com.example.moa.core.network.model

import kotlinx.serialization.Serializable

/*
 * Network DTOs for moa-backend. They mirror the API contract in
 * moa-backend/src/main/kotlin/com/moa/routes/Routes.kt — keep them in sync.
 * DTOs never leave the data layer: repositories map them to core.model types.
 */

/** Every error from moa-backend: `{"error": "..."}` */
@Serializable
data class ErrorResponse(val error: String)

@Serializable
data class HealthResponse(val status: String)

@Serializable
data class FcmTokenRequest(val token: String)
