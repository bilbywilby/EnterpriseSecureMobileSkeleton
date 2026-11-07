package com.example.skeleton

import android.app.Application

class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // TODO: anti-tamper / integrity checks run here, before any UI initialises.
    }
}
