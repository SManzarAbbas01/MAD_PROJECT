package com.example.bmi_app.data.repository

import com.example.bmi_app.data.dao.StepDao
import com.example.bmi_app.data.entity.StepRecord
import kotlinx.coroutines.flow.Flow

class StepRepository(private val stepDao: StepDao) {
    val allRecords: Flow<List<StepRecord>> = stepDao.getAllRecords()

    fun getStepsForDay(startOfDay: Long, endOfDay: Long): Flow<StepRecord?> {
        return stepDao.getStepsForDay(startOfDay, endOfDay)
    }

    suspend fun insert(record: StepRecord) {
        stepDao.insert(record)
    }

    suspend fun delete(record: StepRecord) {
        stepDao.delete(record)
    }
}
