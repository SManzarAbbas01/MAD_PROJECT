package com.example.bmi_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bmi_app.data.database.AppDatabase
import com.example.bmi_app.data.datastore.SettingsManager
import com.example.bmi_app.data.repository.BmiRepository
import com.example.bmi_app.data.repository.StepRepository
import com.example.bmi_app.data.repository.WaterRepository
import com.example.bmi_app.data.repository.WorkoutRepository
import com.example.bmi_app.ui.bmi.BmiScreen
import com.example.bmi_app.ui.navigation.Screen
import com.example.bmi_app.ui.navigation.bottomNavItems
import com.example.bmi_app.ui.steps.StepScreen
import com.example.bmi_app.ui.theme.BMI_AppTheme
import com.example.bmi_app.ui.water.WaterScreen
import com.example.bmi_app.ui.workout.WorkoutScreen
import com.example.bmi_app.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = AppDatabase.getDatabase(this)
        val settingsManager = SettingsManager(this)
        
        val bmiRepository = BmiRepository(database.bmiDao())
        val waterRepository = WaterRepository(database.waterDao())
        val workoutRepository = WorkoutRepository(database.workoutDao())
        val stepRepository = StepRepository(database.stepDao())

        enableEdgeToEdge()
        setContent {
            BMI_AppTheme {
                MainScreen(
                    bmiRepository,
                    waterRepository,
                    workoutRepository,
                    stepRepository,
                    settingsManager
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    bmiRepository: BmiRepository,
    waterRepository: WaterRepository,
    workoutRepository: WorkoutRepository,
    stepRepository: StepRepository,
    settingsManager: SettingsManager
) {
    val navController = rememberNavController()
    
    val bmiViewModel: BmiViewModel = viewModel(factory = BmiViewModelFactory(bmiRepository))
    val waterViewModel: WaterViewModel = viewModel(factory = WaterViewModelFactory(
        androidx.compose.ui.platform.LocalContext.current.applicationContext as android.app.Application,
        waterRepository,
        settingsManager
    ))
    val workoutViewModel: WorkoutViewModel = viewModel(factory = WorkoutViewModelFactory(workoutRepository))
    val stepViewModel: StepViewModel = viewModel(factory = StepViewModelFactory(
        androidx.compose.ui.platform.LocalContext.current.applicationContext as android.app.Application,
        stepRepository,
        settingsManager
    ))

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = { 
                            Icon(
                                imageVector = screen.icon, 
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            ) 
                        },
                        label = { 
                            Text(
                                text = screen.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else null
                            ) 
                        },
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier.padding(innerPadding),
            color = MaterialTheme.colorScheme.surface
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Bmi.route
            ) {
                composable(Screen.Bmi.route) { BmiScreen(bmiViewModel) }
                composable(Screen.Water.route) { WaterScreen(waterViewModel) }
                composable(Screen.Workout.route) { WorkoutScreen(workoutViewModel) }
                composable(Screen.Steps.route) { StepScreen(stepViewModel) }
            }
        }
    }
}
