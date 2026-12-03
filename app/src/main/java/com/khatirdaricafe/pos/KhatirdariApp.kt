package com.khatirdaricafe.pos

import android.app.Application
import com.khatirdaricafe.pos.data.AppDatabase
import com.khatirdaricafe.pos.data.MenuSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class KhatirdariApp : Application() {
    lateinit var database: AppDatabase
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        appScope.launch {
            MenuSeeder.seedIfEmpty(database.menuItemDao())
        }
    }
}
