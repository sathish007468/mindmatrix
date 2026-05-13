package com.sante.priceindex

import android.app.Application
import com.google.firebase.FirebaseApp
import com.sante.priceindex.data.repository.AppContainer
import com.sante.priceindex.notifications.NotificationHelper

class SantePriceApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        NotificationHelper.createChannels(this)
        container = AppContainer(this)
    }
}
