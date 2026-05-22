package com.example.bmi_app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.bmi_app.data.dao.BmiDao
import com.example.bmi_app.data.dao.StepDao
import com.example.bmi_app.data.dao.WaterDao
import com.example.bmi_app.data.dao.WorkoutDao
import com.example.bmi_app.data.entity.BmiRecord
import com.example.bmi_app.data.entity.StepRecord
import com.example.bmi_app.data.entity.WaterLog
import com.example.bmi_app.data.entity.WorkoutItem

@Database(
    entities = [BmiRecord::class, WaterLog::class, WorkoutItem::class, StepRecord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bmiDao(): BmiDao
    abstract fun waterDao(): WaterDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun stepDao(): StepDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
