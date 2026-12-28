package com.adonis.activityweatherforecast.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AppErrorTest {

    // Network error tests
    @Test
    fun `Network error has default message`() {
        val error = AppError.Network()
        assertEquals("No internet connection", error.message)
    }

    @Test
    fun `Network error accepts custom message`() {
        val error = AppError.Network(message = "Custom network error")
        assertEquals("Custom network error", error.message)
    }

    @Test
    fun `Network error is retryable`() {
        val error = AppError.Network()
        assertTrue(error.isRetryable)
    }

    // Server error tests
    @Test
    fun `Server error has default message`() {
        val error = AppError.Server()
        assertEquals("Server unavailable", error.message)
    }

    @Test
    fun `Server error accepts custom message and code`() {
        val error = AppError.Server(message = "Service unavailable", code = 503)
        assertEquals("Service unavailable", error.message)
        assertEquals(503, error.code)
    }

    @Test
    fun `Server error is retryable`() {
        val error = AppError.Server()
        assertTrue(error.isRetryable)
    }

    // Client error tests
    @Test
    fun `Client error has default message`() {
        val error = AppError.Client()
        assertEquals("Invalid request", error.message)
    }

    @Test
    fun `Client error accepts custom message and code`() {
        val error = AppError.Client(message = "City not found", code = 404)
        assertEquals("City not found", error.message)
        assertEquals(404, error.code)
    }

    @Test
    fun `Client error is not retryable`() {
        val error = AppError.Client()
        assertFalse(error.isRetryable)
    }

    // Unknown error tests
    @Test
    fun `Unknown error has default message`() {
        val error = AppError.Unknown()
        assertEquals("Something went wrong", error.message)
    }

    @Test
    fun `Unknown error accepts custom message and cause`() {
        val cause = RuntimeException("Original error")
        val error = AppError.Unknown(message = "Something went wrong", cause = cause)
        assertEquals("Something went wrong", error.message)
        assertEquals(cause, error.cause)
    }

    @Test
    fun `Unknown error is retryable`() {
        val error = AppError.Unknown()
        assertTrue(error.isRetryable)
    }

    // from() factory method tests
    @Test
    fun `from maps IOException to Network error`() {
        val error = AppError.from(IOException("network failed"))
        assertTrue(error is AppError.Network)
        assertEquals("Network error. Check your connection.", error.message)
    }

    @Test
    fun `from maps SocketTimeoutException to Network error`() {
        val error = AppError.from(SocketTimeoutException("timeout"))
        assertTrue(error is AppError.Network)
        assertEquals("Network error. Check your connection.", error.message)
    }

    @Test
    fun `from maps UnknownHostException to Network error`() {
        // UnknownHostException extends IOException
        val error = AppError.from(UnknownHostException("unknown host"))
        assertTrue(error is AppError.Network)
        assertEquals("Network error. Check your connection.", error.message)
    }

    @Test
    fun `from maps generic exception to Unknown error`() {
        val cause = IllegalArgumentException("bad argument")
        val error = AppError.from(cause)
        assertTrue(error is AppError.Unknown)
        assertEquals("bad argument", error.message)
        assertEquals(cause, error.cause)
    }

    @Test
    fun `from uses default message when exception message is null`() {
        val cause = RuntimeException()
        val error = AppError.from(cause)
        assertTrue(error is AppError.Unknown)
        assertEquals("An unexpected error occurred", error.message)
    }
}
