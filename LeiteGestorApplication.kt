package com.leitegestor

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LeiteGestorApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize any global configurations here
    }
}