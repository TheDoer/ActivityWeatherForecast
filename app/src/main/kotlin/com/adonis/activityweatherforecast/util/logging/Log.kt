package com.adonis.activityweatherforecast.util.logging

import java.util.regex.Pattern

object Log {
    private var logger: ILogger? = null
    private var isDebugMode: Boolean = false

    private val ANONYMOUS_CLASS_PATTERN = Pattern.compile("(\\$\\d+)+$")

    @JvmStatic
    fun init(logger: ILogger, isDebug: Boolean) {
        Log.logger = logger
        Log.isDebugMode = isDebug
    }

    @JvmStatic
    fun verbose(message: String) {
        if (isDebugMode) {
            logger?.verbose(buildTag(), message)
        }
    }

    @JvmStatic
    fun debug(message: String) {
        if (isDebugMode) {
            logger?.debug(buildTag(), message)
        }
    }

    @JvmStatic
    fun info(message: String) {
        if (isDebugMode) {
            logger?.info(buildTag(), message)
        }
    }

    @JvmStatic
    fun warn(message: String) {
        if (isDebugMode) {
            logger?.warn(buildTag(), message)
        }
    }

    @JvmStatic
    fun error(message: String) {
        logger?.error(buildTag(), message)
    }

    @JvmStatic
    fun error(message: String, throwable: Throwable) {
        logger?.error(buildTag(), message, throwable)
    }

    private fun buildTag(): String {
        var tag = Throwable().stackTrace
            .firstOrNull { it.className != Log::class.java.name }
            ?.className
            .orEmpty()
            .substringAfterLast('.')

        val matcher = ANONYMOUS_CLASS_PATTERN.matcher(tag)
        if (matcher.find()) {
            tag = matcher.replaceAll("")
        }
        return tag
    }
}
