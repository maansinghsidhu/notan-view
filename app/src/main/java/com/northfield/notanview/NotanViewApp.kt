package com.northfield.notanview

import android.app.Application
import com.northfield.notanview.data.ai.AiCritiqueRepository
import com.northfield.notanview.data.billing.BillingManager
import com.northfield.notanview.data.local.NotanDatabase
import com.northfield.notanview.data.local.UserPreferencesRepository
import com.northfield.notanview.data.sync.CloudSyncRepository

class AppContainer(application: Application) {
    val database: NotanDatabase by lazy { NotanDatabase.getInstance(application) }
    val dao by lazy { database.notanDao() }
    val preferences by lazy { UserPreferencesRepository(application) }
    val billingManager by lazy { BillingManager(application) }
    val aiCritiqueRepository by lazy { AiCritiqueRepository(application) }
    val cloudSyncRepository by lazy { CloudSyncRepository(application) }
}

class NotanViewApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
