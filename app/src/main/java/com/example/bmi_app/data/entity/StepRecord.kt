package com.example.bmi_app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "step_records")
data class StepRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val steps: Int,
    val goal: Int,
    val date: Long
)
