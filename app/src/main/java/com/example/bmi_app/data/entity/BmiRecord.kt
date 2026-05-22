package com.example.bmi_app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bmi_records")
data class BmiRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val weight: Double,
    val height: Double,
    val bmi: Double,
    val category: String,
    val date: Long
)
