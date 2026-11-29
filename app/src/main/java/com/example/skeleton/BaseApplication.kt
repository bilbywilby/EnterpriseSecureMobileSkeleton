package com.example.skeleton

import android.app.Application

class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Anti-tamper verification hooks execute prior to UI layout initialization
    }
}
