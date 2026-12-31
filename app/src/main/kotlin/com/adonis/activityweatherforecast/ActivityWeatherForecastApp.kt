package com.adonis.activityweatherforecast

import android.app.Application
import com.adonis.activityweatherforecast.util.logging.Log
import com.adonis.activityweatherforecast.util.logging.ReleaseTree
import com.adonis.activityweatherforecast.util.logging.TimberLogger
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class ActivityWeatherForecastApp : Application() {

    override fun onCreate() {
        super.onCreate()
        initializeLogging()
    }

    private fun initializeLogging() {
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(ReleaseTree())
        }
        Log.init(TimberLogger(), BuildConfig.DEBUG)
    }
}
