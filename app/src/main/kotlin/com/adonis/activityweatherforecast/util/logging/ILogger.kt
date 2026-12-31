package com.adonis.activityweatherforecast.util.logging

/**
 * Logger interface allowing different implementations for debug/release builds.
 */
interface ILogger {
    fun verbose(tag: String?, message: String)
    fun debug(tag: String?, message: String)
    fun info(tag: String?, message: String)
    fun warn(tag: String?, message: String)
    fun error(tag: String?, message: String)
    fun error(tag: String?, message: String?, throwable: Throwable?)
}
