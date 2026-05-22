package com.example.bmi_app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsManager(private val context: Context) {

    companion object {
        val WATER_GOAL_KEY = intPreferencesKey("water_goal")
        val STEP_GOAL_KEY = intPreferencesKey("step_goal")
        val WATER_REMINDER_KEY = booleanPreferencesKey("water_reminder")
    }

    val waterGoal: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[WATER_GOAL_KEY] ?: 2000
    }

    suspend fun setWaterGoal(goal: Int) {
        context.dataStore.edit { preferences ->
            preferences[WATER_GOAL_KEY] = goal
        }
    }

    val stepGoal: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[STEP_GOAL_KEY] ?: 8000
    }

    suspend fun setStepGoal(goal: Int) {
        context.dataStore.edit { preferences ->
            preferences[STEP_GOAL_KEY] = goal
        }
    }

    val waterReminderEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[WATER_REMINDER_KEY] ?: false
    }

    suspend fun setWaterReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[WATER_REMINDER_KEY] = enabled
        }
    }
}
