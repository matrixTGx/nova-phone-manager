package com.nova.phonemanager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [BatteryHistoryEntity::class], version = 1, exportSchema = false)
abstract class NovaDatabase : RoomDatabase() {
    abstract fun batteryHistoryDao(): BatteryHistoryDao
}
