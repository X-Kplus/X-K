package com.xk.passwordstrength

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class XKApplication : Application() {

    override fun onCreate() {
        super.onCreate()
    }
}
