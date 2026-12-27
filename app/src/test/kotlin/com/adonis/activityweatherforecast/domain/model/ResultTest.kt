package com.adonis.activityweatherforecast.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ResultTest {

    @Test
    fun `Success contains data`() {
        val result = Result.Success("data")

        assertTrue(result.isSuccess)
        assertFalse(result.isError)
        assertEquals("data", result.data)
    }

    @Test
    fun `Error contains message and exception`() {
        val exception = RuntimeException("test")
        val result = Result.Error("error message", exception)

        assertFalse(result.isSuccess)
        assertTrue(result.isError)
        assertEquals("error message", result.message)
        assertEquals(exception, result.exception)
    }

    @Test
    fun `getOrNull returns data for Success`() {
        val result: Result<String> = Result.Success("data")
        assertEquals("data", result.getOrNull())
    }

    @Test
    fun `getOrNull returns null for Error`() {
        val result: Result<String> = Result.Error("error")
        assertNull(result.getOrNull())
    }

    @Test
    fun `getOrDefault returns data for Success`() {
        val result: Result<String> = Result.Success("data")
        assertEquals("data", result.getOrDefault("default"))
    }

    @Test
    fun `getOrDefault returns default for Error`() {
        val result: Result<String> = Result.Error("error")
        assertEquals("default", result.getOrDefault("default"))
    }

    @Test
    fun `getOrThrow returns data for Success`() {
        val result: Result<String> = Result.Success("data")
        assertEquals("data", result.getOrThrow())
    }

    @Test
    fun `getOrThrow throws exception for Error with exception`() {
        val exception = RuntimeException("test error")
        val result: Result<String> = Result.Error("error", exception)

        val thrown = assertThrows<RuntimeException> { result.getOrThrow() }
        assertEquals(exception, thrown)
    }

    @Test
    fun `getOrThrow throws IllegalStateException for Error without exception`() {
        val result: Result<String> = Result.Error("error message")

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
        val result: Result<Int> = Result.Error("error")
        val mapped = result.map { it * 2 }

        assertTrue(mapped is Result.Error)
        assertEquals("error", (mapped as Result.Error).message)
    }

    @Test
    fun `flatMap chains Success results`() {
        val result: Result<Int> = Result.Success(5)
        val chained = result.flatMap { Result.Success(it * 2) }

        assertEquals(10, (chained as Result.Success).data)
    }

    @Test
    fun `flatMap propagates inner Error`() {
        val result: Result<Int> = Result.Success(5)
        val chained = result.flatMap { Result.Error("inner error") }

        assertTrue(chained is Result.Error)
        assertEquals("inner error", (chained as Result.Error).message)
    }

    @Test
    fun `flatMap passes through outer Error`() {
        val result: Result<Int> = Result.Error("outer error")
        val chained = result.flatMap { Result.Success(it * 2) }

        assertTrue(chained is Result.Error)
        assertEquals("outer error", (chained as Result.Error).message)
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
        val result: Result<String> = Result.Error("error")

        result.onSuccess { executed = true }

        assertFalse(executed)
    }

    @Test
    fun `onError executes action for Error`() {
        var capturedMessage: String? = null
        val result: Result<String> = Result.Error("error message")

        result.onError { capturedMessage = it.message }

        assertEquals("error message", capturedMessage)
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
        assertEquals("test error", (result as Result.Error).message)
    }

    @Test
    fun `companion success creates Success`() {
        val result = Result.success("data")

        assertTrue(result is Result.Success)
        assertEquals("data", (result as Result.Success).data)
    }

    @Test
    fun `companion error creates Error`() {
        val result = Result.error("message")

        assertTrue(result is Result.Error)
        assertEquals("message", (result as Result.Error).message)
    }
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
        val result: Result<Int> = Result.Error("something failed")
        val folded = result.fold(
            onSuccess = { "Value: $it" },
            onError = { "Error: ${it.message}" }
        )
        assertEquals("Error: something failed", folded)
    }
