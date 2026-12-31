package com.adonis.activityweatherforecast.util.logging

import android.util.Log
import timber.log.Timber

// Release builds keep errors only; this is the seam where Crashlytics reporting would hook in.
class ReleaseTree : Timber.Tree() {

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (priority < Log.ERROR) {
            return
        }
        if (t != null) {
            Log.e(tag, message, t)
        } else {
            Log.e(tag, message)
        }
    }
}
