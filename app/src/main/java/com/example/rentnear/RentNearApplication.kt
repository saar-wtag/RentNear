package com.example.rentnear

import android.app.Application
import com.example.rentnear.data.auth.SessionManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class RentNearApplication : Application() {
    lateinit var sessionManager: SessionManager

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(applicationContext)
    }
}
