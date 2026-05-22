package com.example.bmi_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bmi_app.data.entity.WorkoutItem
import com.example.bmi_app.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class WorkoutViewModel(private val repository: WorkoutRepository) : ViewModel() {

    private val calendar = Calendar.getInstance()

    private fun getStartOfDay(): Long {
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getEndOfDay(): Long {
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }

    val todayWorkouts: StateFlow<List<WorkoutItem>> = repository.getWorkoutsForDay(getStartOfDay(), getEndOfDay())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.getWorkoutsForDay(getStartOfDay(), getEndOfDay()).collect { list ->
                if (list.isEmpty()) {
                    prePopulateWorkouts()
                }
            }
        }
    }

    private suspend fun prePopulateWorkouts() {
        val defaults = listOf(
            WorkoutItem(name = "Push-ups", sets = 3, reps = 15, isCompleted = false, date = System.currentTimeMillis()),
            WorkoutItem(name = "Squats", sets = 3, reps = 20, isCompleted = false, date = System.currentTimeMillis()),
            WorkoutItem(name = "Plank", sets = 3, reps = 60, isCompleted = false, date = System.currentTimeMillis()),
            WorkoutItem(name = "Jumping Jacks", sets = 3, reps = 30, isCompleted = false, date = System.currentTimeMillis()),
            WorkoutItem(name = "Crunches", sets = 3, reps = 20, isCompleted = false, date = System.currentTimeMillis())
        )
        defaults.forEach { repository.insert(it) }
    }

    fun addWorkout(name: String, sets: Int, reps: Int) {
        viewModelScope.launch {
            repository.insert(WorkoutItem(name = name, sets = sets, reps = reps, isCompleted = false, date = System.currentTimeMillis()))
        }
    }

    fun toggleComplete(item: WorkoutItem) {
        viewModelScope.launch {
            repository.update(item.copy(isCompleted = !item.isCompleted))
        }
    }

    fun deleteWorkout(item: WorkoutItem) {
        viewModelScope.launch {
            repository.delete(item)
        }
    }
}

class WorkoutViewModelFactory(private val repository: WorkoutRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WorkoutViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WorkoutViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
