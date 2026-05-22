package com.example.bmi_app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bmi_app.data.datastore.SettingsManager
import com.example.bmi_app.data.entity.WaterLog
import com.example.bmi_app.data.repository.WaterRepository
import com.example.bmi_app.worker.WaterReminderWorker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

class WaterViewModel(
    application: Application,
    private val repository: WaterRepository,
    private val settingsManager: SettingsManager
) : AndroidViewModel(application) {

    private val calendar = Calendar.getInstance()

    private fun getStartOfDay(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun getEndOfDay(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    val todayTotal: StateFlow<Int> = repository.getTodayTotal(getStartOfDay(), getEndOfDay())
        .map { it ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val waterGoal: StateFlow<Int> = settingsManager.waterGoal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2000)

    val reminderEnabled: StateFlow<Boolean> = settingsManager.waterReminderEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val progress: StateFlow<Float> = combine(todayTotal, waterGoal) { total, goal ->
        if (goal > 0) total.toFloat() / goal.toFloat() else 0f
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    fun logWater(amountMl: Int) {
        viewModelScope.launch {
            repository.insert(WaterLog(amountMl = amountMl, date = System.currentTimeMillis()))
        }
    }

    fun toggleReminder(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setWaterReminderEnabled(enabled)
            if (enabled) {
                scheduleReminder()
            } else {
                cancelReminder()
            }
        }
    }

    private fun scheduleReminder() {
        val workRequest = PeriodicWorkRequestBuilder<WaterReminderWorker>(2, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(getApplication()).enqueueUniquePeriodicWork(
            "WaterReminder",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    private fun cancelReminder() {
        WorkManager.getInstance(getApplication()).cancelUniqueWork("WaterReminder")
    }
}

class WaterViewModelFactory(
    private val application: Application,
    private val repository: WaterRepository,
    private val settingsManager: SettingsManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WaterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WaterViewModel(application, repository, settingsManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
