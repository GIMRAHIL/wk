package com.rahil.workoutroutine.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rahil.workoutroutine.data.OneRepMaxStore
import com.rahil.workoutroutine.data.WorkoutRepository

private const val HOME_ROUTE = "home"
private const val MAXES_ROUTE = "one-rep-maxes"
private const val WORKOUT_ROUTE = "workout/{dayId}"

private fun workoutRoute(dayId: String): String = "workout/$dayId"

@Composable
fun WorkoutApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val store = remember { OneRepMaxStore(context) }
    var oneRepMaxes by remember { mutableStateOf(store.load()) }

    NavHost(
        navController = navController,
        startDestination = HOME_ROUTE,
    ) {
        composable(HOME_ROUTE) {
            HomeScreen(
                days = WorkoutRepository.days,
                oneRepMaxes = oneRepMaxes,
                onEditOneRepMaxes = { navController.navigate(MAXES_ROUTE) },
                onStartWorkout = { dayId -> navController.navigate(workoutRoute(dayId)) },
            )
        }

        composable(MAXES_ROUTE) {
            OneRepMaxScreen(
                current = oneRepMaxes,
                onSave = { updated ->
                    oneRepMaxes = updated
                    store.save(updated)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = WORKOUT_ROUTE,
            arguments = listOf(navArgument("dayId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val dayId = backStackEntry.arguments?.getString("dayId").orEmpty()
            val day = remember(dayId) { WorkoutRepository.getDay(dayId) }
            WorkoutScreen(
                day = day,
                oneRepMaxes = oneRepMaxes,
                onBack = { navController.popBackStack() },
                onFinish = { navController.popBackStack() },
            )
        }
    }
}
