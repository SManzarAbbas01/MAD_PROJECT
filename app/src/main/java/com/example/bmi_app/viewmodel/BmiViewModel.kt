package com.example.bmi_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bmi_app.data.entity.BmiRecord
import com.example.bmi_app.data.repository.BmiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.pow

class BmiViewModel(private val repository: BmiRepository) : ViewModel() {

    private val _weight = MutableStateFlow("")
    val weight: StateFlow<String> = _weight.asStateFlow()

    private val _height = MutableStateFlow("")
    val height: StateFlow<String> = _height.asStateFlow()

    private val _bmiResult = MutableStateFlow<BmiRecord?>(null)
    val bmiResult: StateFlow<BmiRecord?> = _bmiResult.asStateFlow()

    val bmiHistory: StateFlow<List<BmiRecord>> = repository.allRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onWeightChange(value: String) {
        _weight.value = value
    }

    fun onHeightChange(value: String) {
        _height.value = value
    }

    fun calculateBmi() {
        val w = _weight.value.toDoubleOrNull()
        val h = _height.value.toDoubleOrNull()

        if (w != null && h != null && h > 0) {
            val bmiValue = w / (h / 100).pow(2)
            val category = when {
                bmiValue < 18.5 -> "Underweight"
                bmiValue < 25 -> "Normal"
                bmiValue < 30 -> "Overweight"
                else -> "Obese"
            }
            val record = BmiRecord(
                weight = w,
                height = h,
                bmi = bmiValue,
                category = category,
                date = System.currentTimeMillis()
            )
            _bmiResult.value = record
            viewModelScope.launch {
                repository.insert(record)
            }
        }
    }
}

class BmiViewModelFactory(private val repository: BmiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BmiViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BmiViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
