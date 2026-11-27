package com.example.moa.core.network

import com.example.moa.core.network.model.ErrorResponse
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** What went wrong with a backend call, independent of Retrofit/OkHttp types. */
sealed interface ApiError {
    /** Couldn't reach moa-backend at all (server down, no `adb reverse`, no internet). */
    data object Unreachable : ApiError

    /** Server reached but answered too slowly (usually the bank mock waking up). */
    data object Timeout : ApiError

    /**
     * 401. On login: wrong email/password (backend [message]).
     * Elsewhere: the session could not be refreshed → the user must log in again.
     */
    data class Unauthorized(val message: String?) : ApiError

    /** Other 4xx/5xx with the backend's `{"error": "..."}` message. */
    data class Server(val code: Int, val message: String?) : ApiError

    data class Unknown(val cause: Throwable) : ApiError
}

class ApiException(val error: ApiError) : Exception(error.toString())

/** Maps any exception thrown by a Retrofit call to an [ApiError]. */
fun Throwable.toApiError(): ApiError = when (this) {
    is ApiException -> error
    is HttpException -> when (code()) {
        401 -> ApiError.Unauthorized(errorMessage())
        else -> ApiError.Server(code(), errorMessage())
    }
    is SocketTimeoutException -> ApiError.Timeout
    is ConnectException, is UnknownHostException -> ApiError.Unreachable
    is IOException -> ApiError.Unreachable
    else -> ApiError.Unknown(this)
}

private fun HttpException.errorMessage(): String? = runCatching {
    response()?.errorBody()?.string()?.takeIf { it.isNotBlank() }?.let { body ->
        NetworkModule.json.decodeFromString(ErrorResponse.serializer(), body).error
    }
}.getOrNull()
