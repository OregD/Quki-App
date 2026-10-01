package com.prototype001.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PrototypeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Future initialization (e.g., Timber logging, JSON asset pre-checks)
    }
}