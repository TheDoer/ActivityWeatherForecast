package com.adonis.activityweatherforecast.util.logging

import timber.log.Timber

/**
 * Timber-based logger implementation.
 */
class TimberLogger : ILogger {

    override fun verbose(tag: String?, message: String) {
        Timber.tag(tag.orEmpty()).v(message)
    }

    override fun debug(tag: String?, message: String) {
        Timber.tag(tag.orEmpty()).d(message)
    }

    override fun info(tag: String?, message: String) {
        Timber.tag(tag.orEmpty()).i(message)
    }

    override fun warn(tag: String?, message: String) {
        Timber.tag(tag.orEmpty()).w(message)
    }

    override fun error(tag: String?, message: String) {
        Timber.tag(tag.orEmpty()).e(message)
    }

    override fun error(tag: String?, message: String?, throwable: Throwable?) {
        Timber.tag(tag.orEmpty()).e(throwable, message)
    }
}
