package com.example.bmi_app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Bmi : Screen("bmi", "BMI", Icons.Rounded.MonitorWeight)
    object Water : Screen("water", "Water", Icons.Rounded.WaterDrop)
    object Workout : Screen("workout", "Workout", Icons.Rounded.FitnessCenter)
    object Steps : Screen("steps", "Steps", Icons.Rounded.DirectionsRun)
}

val bottomNavItems = listOf(
    Screen.Bmi,
    Screen.Water,
    Screen.Workout,
    Screen.Steps
)
