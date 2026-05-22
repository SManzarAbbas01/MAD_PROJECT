package com.example.bmi_app.data.repository

import com.example.bmi_app.data.dao.BmiDao
import com.example.bmi_app.data.entity.BmiRecord
import kotlinx.coroutines.flow.Flow

class BmiRepository(private val bmiDao: BmiDao) {
    val allRecords: Flow<List<BmiRecord>> = bmiDao.getAllRecords()

    suspend fun insert(record: BmiRecord) {
        bmiDao.insert(record)
    }

    suspend fun delete(record: BmiRecord) {
        bmiDao.delete(record)
    }
}
