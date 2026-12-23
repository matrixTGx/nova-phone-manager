package com.nova.phonemanager

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.nova.phonemanager.di.AppContainer

class NovaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val cleanerChannel = NotificationChannel(
                CHANNEL_CLEANER,
                "Scheduled Cleaning",
                NotificationManager.IMPORTANCE_LOW
            )
            val thermalChannel = NotificationChannel(
                CHANNEL_THERMAL,
                "Thermal & Battery Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            nm.createNotificationChannel(cleanerChannel)
            nm.createNotificationChannel(thermalChannel)
        }
    }

    companion object {
        const val CHANNEL_CLEANER = "nova_cleaner"
        const val CHANNEL_THERMAL = "nova_thermal"
    }
}
