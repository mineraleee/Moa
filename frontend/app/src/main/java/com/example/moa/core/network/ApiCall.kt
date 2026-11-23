package com.example.moa.core.network

import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs a backend call and wraps the outcome in a [Result].
 * Any failure becomes an [ApiException] carrying a typed [ApiError];
 * coroutine cancellation is re-thrown so it isn't swallowed.
 */
suspend fun <T> apiCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(ApiException(e.toApiError()))
    }

/** The typed error of a failed [Result] from [apiCall]. */
val Throwable.apiError: ApiError get() = (this as? ApiException)?.error ?: toApiError()
