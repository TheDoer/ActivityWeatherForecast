package com.adonis.activityweatherforecast.util.logging

import java.util.regex.Pattern

/**
 * Centralized logging facade with auto-generated tags from stack trace.
 * 
 * Debug/verbose logs are suppressed in release builds.
 * Error logs are always enabled and can be forwarded to crash reporting.
 * 
 * Usage:
 * ```
 * Log.debug("Loading forecast for city")
 * Log.error("Failed to fetch forecast", exception)
 * ```
 */
object Log {
    private var logger: ILogger? = null
    private var isDebugMode: Boolean = false

    /** Pattern to clean up anonymous class names in tags. */
    private val ANONYMOUS_CLASS_PATTERN = Pattern.compile("(\\$\\d+)+$")

    /**
     * Initialize the logger. Call from Application.onCreate().
     */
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
        logger?.info(buildTag(), message)
    }

    @JvmStatic
    fun warn(message: String) {
        logger?.warn(buildTag(), message)
    }

    @JvmStatic
    fun error(message: String) {
        logger?.error(buildTag(), message)
    }

    @JvmStatic
    fun error(message: String, throwable: Throwable) {
        logger?.error(buildTag(), message, throwable)
    }

    /**
     * Constructs a tag from the calling class name.
     * Strips package prefix and cleans up anonymous class suffixes.
     */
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
