package com.example.bmi_app.data.repository

import com.example.bmi_app.data.dao.WorkoutDao
import com.example.bmi_app.data.entity.WorkoutItem
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(private val workoutDao: WorkoutDao) {
    val allWorkouts: Flow<List<WorkoutItem>> = workoutDao.getAllWorkouts()

    fun getWorkoutsForDay(startOfDay: Long, endOfDay: Long): Flow<List<WorkoutItem>> {
        return workoutDao.getWorkoutsForDay(startOfDay, endOfDay)
    }

    suspend fun insert(item: WorkoutItem) {
        workoutDao.insert(item)
    }

    suspend fun update(item: WorkoutItem) {
        workoutDao.update(item)
    }

    suspend fun delete(item: WorkoutItem) {
        workoutDao.delete(item)
    }
}
