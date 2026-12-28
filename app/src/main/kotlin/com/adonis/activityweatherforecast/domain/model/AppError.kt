package com.adonis.activityweatherforecast.domain.model

import java.io.IOException

sealed class AppError(
    open val message: String,
    open val cause: Throwable? = null,
) {
    data class Network(
        override val message: String = "No internet connection",
        override val cause: Throwable? = null,
    ) : AppError(message, cause)

    data class Server(
        override val message: String = "Server unavailable",
        val code: Int? = null,
        override val cause: Throwable? = null,
    ) : AppError(message, cause)

    data class Client(
        override val message: String = "Invalid request",
        val code: Int? = null,
        override val cause: Throwable? = null,
    ) : AppError(message, cause)

    data class Unknown(
        override val message: String = "Something went wrong",
        override val cause: Throwable? = null,
    ) : AppError(message, cause)

    val isRetryable: Boolean
        get() = this !is Client

    companion object {
        fun from(throwable: Throwable): AppError = when (throwable) {
            is IOException -> Network(
                message = "Network error. Check your connection.",
                cause = throwable
            )
            is retrofit2.HttpException -> {
                val code = throwable.code()
                when {
                    code in 400..499 -> Client(
                        message = "Request failed",
                        code = code,
                        cause = throwable
                    )
                    code in 500..599 -> Server(
                        message = "Server error. Please try again later.",
                        code = code,
                        cause = throwable
                    )
                    else -> Unknown(
                        message = throwable.message ?: "HTTP error $code",
                        cause = throwable
                    )
                }
            }
            else -> Unknown(
                message = throwable.message ?: "An unexpected error occurred",
                cause = throwable
            )
        }
    }
}
