package com.example.bmi_app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.bmi_app.data.entity.StepRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface StepDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: StepRecord)

    @Delete
    suspend fun delete(record: StepRecord)

    @Query("SELECT * FROM step_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<StepRecord>>

    @Query("SELECT * FROM step_records WHERE date >= :startOfDay AND date <= :endOfDay LIMIT 1")
    fun getStepsForDay(startOfDay: Long, endOfDay: Long): Flow<StepRecord?>
}
