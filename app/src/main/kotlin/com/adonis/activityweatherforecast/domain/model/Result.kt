package com.adonis.activityweatherforecast.domain.model

/**
 * A generic result wrapper for operations that can succeed or fail.
 * Similar to Kotlin's Result but with explicit error typing.
 *
 * Usage:
 * ```
 * when (val result = repository.getCities(query)) {
 *     is Result.Success -> showCities(result.data)
 *     is Result.Error -> showError(result.message)
 * }
 * ```
 */
sealed class Result<out T> {

    /**
     * Represents a successful operation with data.
     */
    data class Success<T>(val data: T) : Result<T>()

    /**
     * Represents a failed operation with a typed error.
     */
    data class Error(
        val error: AppError,
    ) : Result<Nothing>() {
        /**
         * Convenience property for backward compatibility.
         */
        val message: String get() = error.message
        
        /**
         * Convenience property for backward compatibility.
         */
        val exception: Throwable? get() = error.cause
    }

    /**
     * Returns true if this is a Success result.
     */
    val isSuccess: Boolean
        get() = this is Success

    /**
     * Returns true if this is an Error result.
     */
    val isError: Boolean
        get() = this is Error

    /**
     * Returns the data if Success, or null if Error.
     */
    fun getOrNull(): T? = when (this) {
        is Success -> data
        is Error -> null
    }

    /**
     * Returns the data if Success, or the default value if Error.
     */
    fun getOrDefault(default: @UnsafeVariance T): T = when (this) {
        is Success -> data
        is Error -> default
    }

    /**
     * Returns the data if Success, or throws the exception if Error.
     */
    fun getOrThrow(): T = when (this) {
        is Success -> data
        is Error -> throw exception ?: IllegalStateException(message)
    }

    /**
     * Transforms the data if Success, passes through Error unchanged.
     */
    inline fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
    }

    /**
     * Transforms the data if Success (with a function that returns Result),
     * passes through Error unchanged.
     */
    inline fun <R> flatMap(transform: (T) -> Result<R>): Result<R> = when (this) {
        is Success -> transform(data)
        is Error -> this
    }

    /**
     * Executes the given block if this is a Success.
     */
    inline fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(data)
        return this
    }

    /**
     * Executes the given block if this is an Error.
     */
    inline fun onError(action: (Error) -> Unit): Result<T> {
        if (this is Error) action(this)
        return this
    }

    /**
     * Transforms this Result into a value by handling both cases.
     * Forces exhaustive handling of Success and Error.
     */
    inline fun <R> fold(
        onSuccess: (T) -> R,
        onError: (Error) -> R,
    ): R = when (this) {
        is Success -> onSuccess(data)
        is Error -> onError(this)
    }

    companion object {
        /**
         * Creates a Success result.
         */
        fun <T> success(data: T): Result<T> = Success(data)

        /**
         * Creates an Error result from an AppError.
         */
        fun error(appError: AppError): Result<Nothing> = Error(appError)

        /**
         * Creates an Error result from a message (convenience for simple cases).
         */
        fun error(message: String, exception: Throwable? = null): Result<Nothing> =
            Error(AppError.Unknown(message, exception))

        /**
         * Creates an Error result from an exception, automatically mapping to AppError type.
         */
        fun fromException(exception: Throwable): Result<Nothing> =
            Error(AppError.from(exception))

        /**
         * Wraps a suspending block in a Result, catching any exceptions
         * and mapping them to typed AppError.
         */
        inline fun <T> runCatching(block: () -> T): Result<T> {
            return try {
                Success(block())
            } catch (e: Exception) {
                Error(AppError.from(e))
            }
        }
    }
}
