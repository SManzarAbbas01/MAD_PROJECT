package com.example.bmi_app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bmi_app.ui.bmi.BmiScreen
import com.example.bmi_app.ui.steps.StepScreen
import com.example.bmi_app.ui.water.WaterScreen
import com.example.bmi_app.ui.workout.WorkoutScreen
import com.example.bmi_app.viewmodel.BmiViewModel
import com.example.bmi_app.viewmodel.StepViewModel
import com.example.bmi_app.viewmodel.WaterViewModel
import com.example.bmi_app.viewmodel.WorkoutViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object BMI : Screen("bmi", "BMI", Icons.Default.MonitorWeight)
    object Water : Screen("water", "Water", Icons.Default.WaterDrop)
    object Workout : Screen("workout", "Workout", Icons.Default.FitnessCenter)
    object Steps : Screen("steps", "Steps", Icons.Default.DirectionsWalk)
}

@Composable
fun MainScreen(
    bmiViewModel: BmiViewModel,
    waterViewModel: WaterViewModel,
    workoutViewModel: WorkoutViewModel,
    stepViewModel: StepViewModel
) {
    val navController = rememberNavController()
    val screens = listOf(Screen.BMI, Screen.Water, Screen.Workout, Screen.Steps)

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.BMI.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.BMI.route) { BmiScreen(bmiViewModel) }
            composable(Screen.Water.route) { WaterScreen(waterViewModel) }
            composable(Screen.Workout.route) { WorkoutScreen(workoutViewModel) }
            composable(Screen.Steps.route) { StepScreen(stepViewModel) }
        }
    }
}
