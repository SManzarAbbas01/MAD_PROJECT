package com.example.bmi_app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.bmi_app.data.entity.WaterLog
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: WaterLog)

    @Delete
    suspend fun delete(log: WaterLog)

    @Query("SELECT * FROM water_logs ORDER BY date DESC")
    fun getAllLogs(): Flow<List<WaterLog>>

    @Query("SELECT SUM(amountMl) FROM water_logs WHERE date >= :startOfDay AND date <= :endOfDay")
    fun getTodayTotal(startOfDay: Long, endOfDay: Long): Flow<Int?>
}
