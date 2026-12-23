package com.nova.phonemanager.di

import android.content.Context
import androidx.room.Room
import com.nova.phonemanager.data.local.NovaDatabase
import com.nova.phonemanager.data.local.PreferencesManager
import com.nova.phonemanager.data.repository.AppManagerRepository
import com.nova.phonemanager.data.repository.NetworkRepository
import com.nova.phonemanager.data.repository.StorageScannerRepository
import com.nova.phonemanager.data.repository.SystemMetricsRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: NovaDatabase by lazy {
        Room.databaseBuilder(appContext, NovaDatabase::class.java, "nova_local.db")
            .fallbackToDestructiveMigration()
            .build()
    }

    val preferencesManager by lazy { PreferencesManager(appContext) }
    val systemMetricsRepository by lazy { SystemMetricsRepository(appContext) }
    val storageScannerRepository by lazy { StorageScannerRepository(appContext) }
    val appManagerRepository by lazy { AppManagerRepository(appContext) }
    val networkRepository by lazy { NetworkRepository(appContext) }
}
