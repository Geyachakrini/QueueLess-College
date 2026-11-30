package com.queueless.college

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.queueless.college.core.ServiceLocator

class QueueLessApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        val nightMode = if (ServiceLocator.preferences.isDarkModeEnabled) {
            AppCompatDelegate.MODE_NIGHT_YES
        } else {
            AppCompatDelegate.MODE_NIGHT_NO
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }
}
