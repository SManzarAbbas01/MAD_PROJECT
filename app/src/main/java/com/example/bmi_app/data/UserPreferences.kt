package com.example.bmi_app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {
    companion object {
        val WATER_GOAL_KEY = intPreferencesKey("water_goal")
    }

    val waterGoal: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[WATER_GOAL_KEY] ?: 2000
    }

    suspend fun saveWaterGoal(goal: Int) {
        context.dataStore.edit { preferences ->
            preferences[WATER_GOAL_KEY] = goal
        }
    }
}
