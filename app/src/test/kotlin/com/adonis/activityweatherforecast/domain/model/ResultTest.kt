package com.adonis.activityweatherforecast.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.io.IOException
import java.net.UnknownHostException

class ResultTest {

    @Test
    fun `Success contains data`() {
        val result = Result.Success("data")

        assertTrue(result.isSuccess)
        assertFalse(result.isError)
        assertEquals("data", result.data)
    }

    @Test
    fun `Error contains AppError`() {
        val error = AppError.Network(message = "Connection failed")
        val result = Result.Error(error)

        assertFalse(result.isSuccess)
        assertTrue(result.isError)
        assertEquals(error, result.error)
        assertEquals("Connection failed", result.error.message)
    }

    @Test
    fun `getOrNull returns data for Success`() {
        val result: Result<String> = Result.Success("data")
        assertEquals("data", result.getOrNull())
    }

    @Test
    fun `getOrNull returns null for Error`() {
        val result: Result<String> = Result.Error(AppError.Unknown())
        assertNull(result.getOrNull())
    }

    @Test
    fun `getOrDefault returns data for Success`() {
        val result: Result<String> = Result.Success("data")
        assertEquals("data", result.getOrDefault("default"))
    }

    @Test
    fun `getOrDefault returns default for Error`() {
        val result: Result<String> = Result.Error(AppError.Unknown())
        assertEquals("default", result.getOrDefault("default"))
    }

    @Test
    fun `getOrThrow returns data for Success`() {
        val result: Result<String> = Result.Success("data")
        assertEquals("data", result.getOrThrow())
    }

    @Test
    fun `getOrThrow throws exception for Error with cause`() {
        val cause = RuntimeException("test error")
        val result: Result<String> = Result.Error(AppError.Unknown(message = "error", cause = cause))

        val thrown = assertThrows<RuntimeException> { result.getOrThrow() }
        assertEquals(cause, thrown)
    }

    @Test
    fun `getOrThrow throws IllegalStateException for Error without cause`() {
        val result: Result<String> = Result.Error(AppError.Unknown(message = "error message"))

        val thrown = assertThrows<IllegalStateException> { result.getOrThrow() }
        assertEquals("error message", thrown.message)
    }

    @Test
    fun `map transforms Success data`() {
        val result: Result<Int> = Result.Success(5)
        val mapped = result.map { it * 2 }

        assertEquals(10, (mapped as Result.Success).data)
    }

    @Test
    fun `map passes through Error unchanged`() {
        val error = AppError.Network()
        val result: Result<Int> = Result.Error(error)
        val mapped = result.map { it * 2 }

        assertTrue(mapped is Result.Error)
        assertEquals(error, (mapped as Result.Error).error)
    }

    @Test
    fun `flatMap chains Success results`() {
        val result: Result<Int> = Result.Success(5)
        val chained = result.flatMap { Result.Success(it * 2) }

        assertEquals(10, (chained as Result.Success).data)
    }

    @Test
    fun `flatMap propagates inner Error`() {
        val error = AppError.Server(code = 500)
        val result: Result<Int> = Result.Success(5)
        val chained = result.flatMap { Result.Error(error) }

        assertTrue(chained is Result.Error)
        assertEquals(error, (chained as Result.Error).error)
    }

    @Test
    fun `flatMap passes through outer Error`() {
        val error = AppError.Client(code = 404, message = "Not found")
        val result: Result<Int> = Result.Error(error)
        val chained = result.flatMap { Result.Success(it * 2) }

        assertTrue(chained is Result.Error)
        assertEquals(error, (chained as Result.Error).error)
    }

    @Test
    fun `onSuccess executes action for Success`() {
        var captured: String? = null
        val result: Result<String> = Result.Success("data")

        result.onSuccess { captured = it }

        assertEquals("data", captured)
    }

    @Test
    fun `onSuccess does not execute action for Error`() {
        var executed = false
        val result: Result<String> = Result.Error(AppError.Unknown())

        result.onSuccess { executed = true }

        assertFalse(executed)
    }

    @Test
    fun `onError executes action for Error`() {
        var capturedError: AppError? = null
        val error = AppError.Network(message = "error message")
        val result: Result<String> = Result.Error(error)

        result.onError { capturedError = it.error }

        assertEquals(error, capturedError)
        assertEquals("error message", capturedError?.message)
    }

    @Test
    fun `onError does not execute action for Success`() {
        var executed = false
        val result: Result<String> = Result.Success("data")

        result.onError { executed = true }

        assertFalse(executed)
    }

    @Test
    fun `runCatching returns Success for successful block`() {
        val result = Result.runCatching { "data" }

        assertTrue(result is Result.Success)
        assertEquals("data", (result as Result.Success).data)
    }

    @Test
    fun `runCatching returns Error for throwing block`() {
        val result = Result.runCatching<String> { throw RuntimeException("test error") }

        assertTrue(result is Result.Error)
        assertTrue((result as Result.Error).error is AppError.Unknown)
        assertEquals("test error", result.message)
    }

    @Test
    fun `fromException maps IOException to Network error`() {
        val result = Result.fromException(IOException("network error"))

        assertTrue(result is Result.Error)
        assertTrue((result as Result.Error).error is AppError.Network)
    }

    @Test
    fun `fromException maps UnknownHostException to Network error`() {
        val result = Result.fromException(UnknownHostException("no host"))

        assertTrue(result is Result.Error)
        assertTrue((result as Result.Error).error is AppError.Network)
    }

    @Test
    fun `companion success creates Success`() {
        val result = Result.success("data")

        assertTrue(result is Result.Success)
        assertEquals("data", (result as Result.Success).data)
    }

    @Test
    fun `companion error creates Error from AppError`() {
        val error = AppError.Server(code = 503)
        val result = Result.error(error)

        assertTrue(result is Result.Error)
        assertEquals(error, (result as Result.Error).error)
    }

    @Test
    fun `companion error creates Error from string message`() {
        val result = Result.error("something failed")

        assertTrue(result is Result.Error)
        assertTrue((result as Result.Error).error is AppError.Unknown)
        assertEquals("something failed", result.message)
    }

    @Test
    fun `fold returns onSuccess result for Success`() {
        val result: Result<Int> = Result.Success(5)
        val folded = result.fold(
            onSuccess = { "Value: $it" },
            onError = { "Error: ${it.message}" }
        )
        assertEquals("Value: 5", folded)
    }

    @Test
    fun `fold returns onError result for Error`() {
        val result: Result<Int> = Result.Error(AppError.Unknown(message = "something failed"))
        val folded = result.fold(
            onSuccess = { "Value: $it" },
            onError = { "Error: ${it.message}" }
        )
        assertEquals("Error: something failed", folded)
    }
}
