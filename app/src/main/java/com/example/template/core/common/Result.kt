package com.example.template.core.common

sealed class Result<out T> {
    data class Success<T>(
        val data: T,
        /** HTTP status when the value came from an API call (e.g. 200). Null for local/domain results. */
        val statusCode: Int? = null,
    ) : Result<T>()

    data class Error(
        val error: AppError,
        /** HTTP status when the failure came from an API call (e.g. 400, 401). Null for local/domain errors. */
        val statusCode: Int? = error.statusCode,
    ) : Result<Nothing>()

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error

    fun getOrNull(): T? = (this as? Success)?.data

    inline fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(data), statusCode)
        is Error -> this
    }

    inline fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(data)
        return this
    }

    inline fun onError(action: (AppError) -> Unit): Result<T> {
        if (this is Error) action(error)
        return this
    }
}

sealed class AppError {
    abstract val message: String
    abstract val statusCode: Int?

    data class Network(
        override val message: String = "Network error. Check your connection.",
        override val statusCode: Int? = null,
    ) : AppError()

    data class Unauthorized(
        override val message: String = "Invalid credentials.",
        override val statusCode: Int? = null,
    ) : AppError()

    data class Validation(
        override val message: String,
        override val statusCode: Int? = null,
    ) : AppError()

    data class NotFound(
        override val message: String = "Not found.",
        override val statusCode: Int? = null,
    ) : AppError()

    data class Unknown(
        override val message: String = "Something went wrong.",
        override val statusCode: Int? = null,
    ) : AppError()

    /** User-facing text with optional HTTP code for debugging. */
    fun displayMessage(): String =
        if (statusCode != null) "$message (HTTP $statusCode)" else message
}

object Constants {
    const val BASE_URL = "https://reqres.in/api/"
    const val DEMO_EMAIL = "eve.holt@reqres.in"
    const val DEMO_PASSWORD = "cityslicka"
    const val MIN_PASSWORD_LENGTH = 6
    const val MIN_NAME_LENGTH = 2
    const val SPLASH_DURATION_MS = 2200L
    const val MAX_HISTORY_ITEMS = 20
}
