package com.example.bmi_app.data.repository

import com.example.bmi_app.data.dao.WaterDao
import com.example.bmi_app.data.entity.WaterLog
import kotlinx.coroutines.flow.Flow

class WaterRepository(private val waterDao: WaterDao) {
    val allLogs: Flow<List<WaterLog>> = waterDao.getAllLogs()

    fun getTodayTotal(startOfDay: Long, endOfDay: Long): Flow<Int?> {
        return waterDao.getTodayTotal(startOfDay, endOfDay)
    }

    suspend fun insert(log: WaterLog) {
        waterDao.insert(log)
    }

    suspend fun delete(log: WaterLog) {
        waterDao.delete(log)
    }
}
