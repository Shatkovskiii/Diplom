package com.example.student

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.student.ui.theme.StudentTheme
import com.example.student.ui.theme.ThemeViewModel
import com.example.student.ui.screens.*

class MainActivity : ComponentActivity() {
    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudentTheme(darkTheme = themeViewModel.isDarkTheme, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StudentApp(themeViewModel)
                }
            }
        }
    }
}

@Composable
fun StudentApp(themeViewModel: ThemeViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main") {
        composable("main") { MainScreen(navController) }
        composable("today_schedule") { TodayScheduleScreen(navController) }
        composable("week_schedule") { WeekScheduleScreen(navController) }
        composable(
            "edit_subject?dayOfWeek={dayOfWeek}",
            arguments = listOf(navArgument("dayOfWeek") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { backStackEntry ->
            EditSubjectScreen(
                navController = navController,
                dayOfWeek = backStackEntry.arguments?.getInt("dayOfWeek")
            )
        }
        composable("settings") {
            SettingsScreen(navController, themeViewModel)
        }
        composable("tasks") {
            TasksScreen(navController)
        }
        composable("grades") {
            GradesScreen(navController)
        }
        composable("teachers") {
            TeachersScreen(navController)
        }
    }
}
