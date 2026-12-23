package com.nova.phonemanager.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "battery_history")
data class BatteryHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val levelPercent: Int,
    val temperatureC: Float,
    val voltageMv: Int,
    val isCharging: Boolean
)

@Dao
interface BatteryHistoryDao {
    @Insert
    suspend fun insert(entry: BatteryHistoryEntity)

    @Query("SELECT * FROM battery_history WHERE timestampMs >= :sinceMs ORDER BY timestampMs ASC")
    fun observeSince(sinceMs: Long): Flow<List<BatteryHistoryEntity>>

    @Query("DELETE FROM battery_history WHERE timestampMs < :cutoffMs")
    suspend fun pruneOlderThan(cutoffMs: Long)
}
