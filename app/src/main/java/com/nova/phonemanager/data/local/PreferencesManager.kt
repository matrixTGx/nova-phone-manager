package com.nova.phonemanager.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "nova_settings")

class PreferencesManager(private val context: Context) {
    private val darkThemeKey = booleanPreferencesKey("dark_theme")
    private val autoCleanEnabledKey = booleanPreferencesKey("auto_clean_enabled")
    private val overheatThresholdKey = floatPreferencesKey("overheat_threshold_c")

    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { it[darkThemeKey] ?: true }
    val isAutoCleanEnabled: Flow<Boolean> = context.dataStore.data.map { it[autoCleanEnabledKey] ?: false }
    val overheatThresholdC: Flow<Float> = context.dataStore.data.map { it[overheatThresholdKey] ?: 42.0f }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[darkThemeKey] = enabled }
    }

    suspend fun setAutoCleanEnabled(enabled: Boolean) {
        context.dataStore.edit { it[autoCleanEnabledKey] = enabled }
    }

    suspend fun setOverheatThreshold(tempC: Float) {
        context.dataStore.edit { it[overheatThresholdKey] = tempC }
    }
}
