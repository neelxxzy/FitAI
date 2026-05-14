package com.fitai.fitai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.fitai.fitai.ui.auth.LoginScreen
import com.fitai.fitai.ui.auth.RegisterScreen
import com.fitai.fitai.ui.dashboard.DashboardScreen
import com.fitai.fitai.ui.workout.WorkoutListScreen
import com.fitai.fitai.ui.workout.AddWorkoutScreen
import com.fitai.fitai.ui.ai.AiCoachScreen
import com.fitai.fitai.viewmodel.WorkoutViewModel

object Routes {
    const val LOGIN        = "login"
    const val REGISTER     = "register"
    const val DASHBOARD    = "dashboard"
    const val WORKOUT_LIST = "workout_list"
    const val ADD_WORKOUT  = "add_workout"
    const val EDIT_WORKOUT = "edit_workout/{workoutId}"
    const val AI_COACH     = "ai_coach"

    fun editWorkout(workoutId: String) = "edit_workout/$workoutId"
}

@Composable
fun FitAINavGraph(
    navController: NavHostController,
    startDestination: String = Routes.LOGIN
) {
    // Share one WorkoutViewModel across list + add + edit screens
    val workoutViewModel: WorkoutViewModel = viewModel()

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onNavigateToWorkouts = { navController.navigate(Routes.WORKOUT_LIST) },
                onNavigateToAiCoach  = { navController.navigate(Routes.AI_COACH) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.WORKOUT_LIST) {
            WorkoutListScreen(
                onAddWorkout = { navController.navigate(Routes.ADD_WORKOUT) },
                onEditWorkout = { workout ->
                    navController.navigate(Routes.editWorkout(workout.id))
                },
                onNavigateBack = { navController.popBackStack() },
                workoutViewModel = workoutViewModel
            )
        }

        composable(Routes.ADD_WORKOUT) {
            AddWorkoutScreen(
                onSaved        = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() },
                workoutViewModel = workoutViewModel
            )
        }

        composable(
            route = Routes.EDIT_WORKOUT,
            arguments = listOf(navArgument("workoutId") { type = NavType.StringType })
        ) { backStackEntry ->
            val workoutId = backStackEntry.arguments?.getString("workoutId") ?: ""
            // Find the workout from the current state
            val workouts = (workoutViewModel.uiState.value as?
                com.fitai.fitai.viewmodel.WorkoutUiState.Success)?.workouts ?: emptyList()
            val workout = workouts.find { it.id == workoutId }

            AddWorkoutScreen(
                onSaved        = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() },
                existingWorkout = workout,
                workoutViewModel = workoutViewModel
            )
        }

        composable(Routes.AI_COACH) {
            AiCoachScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
