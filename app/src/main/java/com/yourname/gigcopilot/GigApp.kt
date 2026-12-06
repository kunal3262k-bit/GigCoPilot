package com.yourname.gigcopilot

import android.app.Application
import com.yourname.gigcopilot.data.AppDatabase

class GigApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Pre-init database
        AppDatabase.get(this)
    }
}
