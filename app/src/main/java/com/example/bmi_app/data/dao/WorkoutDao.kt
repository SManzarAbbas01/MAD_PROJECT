package com.example.bmi_app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.bmi_app.data.entity.WorkoutItem
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WorkoutItem)

    @Update
    suspend fun update(item: WorkoutItem)

    @Delete
    suspend fun delete(item: WorkoutItem)

    @Query("SELECT * FROM workout_items WHERE date >= :startOfDay AND date <= :endOfDay ORDER BY id ASC")
    fun getWorkoutsForDay(startOfDay: Long, endOfDay: Long): Flow<List<WorkoutItem>>

    @Query("SELECT * FROM workout_items ORDER BY date DESC")
    fun getAllWorkouts(): Flow<List<WorkoutItem>>
}
