package com.zapt.notiflogger

import android.app.Application
import com.zapt.notiflogger.data.ZaptDatabase
import com.zapt.notiflogger.data.ZaptPreferences

class ZaptApp : Application() {
    lateinit var database: ZaptDatabase
        private set

    lateinit var preferences: ZaptPreferences
        private set

    override fun onCreate() {
        super.onCreate()
        database = ZaptDatabase.getInstance(this)
        preferences = ZaptPreferences(this)
    }
}
