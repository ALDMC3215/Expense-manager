package com.hesabketab.app

import android.app.Application
import com.hesabketab.app.data.db.AppDatabase

class HesabKetabApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Trigger initial DB setup and default seeding
        AppDatabase.getInstance(this)
    }
}
