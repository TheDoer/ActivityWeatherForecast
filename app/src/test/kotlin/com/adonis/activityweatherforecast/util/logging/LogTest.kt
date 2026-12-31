package com.adonis.activityweatherforecast.util.logging

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class LogTest {

    private class FakeLogger : ILogger {
        val messages = mutableListOf<String>()

        override fun verbose(tag: String?, message: String) {
            messages += "verbose:$message"
        }

        override fun debug(tag: String?, message: String) {
            messages += "debug:$message"
        }

        override fun info(tag: String?, message: String) {
            messages += "info:$message"
        }

        override fun warn(tag: String?, message: String) {
            messages += "warn:$message"
        }

        override fun error(tag: String?, message: String) {
            messages += "error:$message"
        }

        override fun error(tag: String?, message: String?, throwable: Throwable?) {
            messages += "error:$message"
        }
    }

    @Test
    fun `debug mode forwards all levels`() {
        val logger = FakeLogger()
        Log.init(logger, isDebug = true)

        Log.verbose("v")
        Log.debug("d")
        Log.info("i")
        Log.warn("w")
        Log.error("e")

        assertEquals(
            listOf("verbose:v", "debug:d", "info:i", "warn:w", "error:e"),
            logger.messages,
        )
    }

    @Test
    fun `release mode suppresses everything below error`() {
        val logger = FakeLogger()
        Log.init(logger, isDebug = false)

        Log.verbose("v")
        Log.debug("d")
        Log.info("i")
        Log.warn("w")
        Log.error("e")

        assertEquals(listOf("error:e"), logger.messages)
    }

    @Test
    fun `release mode forwards errors with throwables`() {
        val logger = FakeLogger()
        Log.init(logger, isDebug = false)

        Log.error("failed", RuntimeException("boom"))

        assertTrue(logger.messages.single().startsWith("error:failed"))
    }
}
