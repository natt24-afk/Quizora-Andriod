package com.example.quizora.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.quizora.ui.screens.SplashScreen
import com.example.quizora.ui.screens.WelcomeScreen
import com.example.quizora.ui.screens.SignInScreen
import com.example.quizora.ui.screens.SignUpScreen
import com.example.quizora.ui.screens.HomeScreen
import com.example.quizora.ui.screens.ProfileScreen
import com.example.quizora.ui.screens.BrowseQuizzesScreen
import com.example.quizora.ui.screens.HistoryScreen
import com.example.quizora.ui.screens.QuizAttemptScreen
import com.example.quizora.ui.screens.QuizTakingScreen
import com.example.quizora.ui.screens.ResultScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }
        composable(Screen.Welcome.route) {
            WelcomeScreen(navController = navController)
        }
        composable(Screen.SignIn.route) {
            SignInScreen(navController = navController)
        }
        composable(Screen.SignUp.route) {
            SignUpScreen(navController = navController)
        }
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.BrowseQuizzes.route) {
            BrowseQuizzesScreen(navController = navController)
        }
        composable(Screen.History.route) {
            HistoryScreen(navController = navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
        composable(
            route = Screen.QuizAttempt.route,
            arguments = listOf(navArgument("quizId") { type = NavType.IntType })
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments?.getInt("quizId") ?: 9
            QuizAttemptScreen(quizId = quizId, navController = navController)
        }
        composable(
            route = Screen.QuizTaking.route,
            arguments = listOf(navArgument("attemptId") { type = NavType.IntType })
        ) { backStackEntry ->
            val attemptId = backStackEntry.arguments?.getInt("attemptId") ?: 1
            QuizTakingScreen(attemptId = attemptId, navController = navController)
        }
        composable(
            route = Screen.Result.route,
            arguments = listOf(navArgument("attemptId") { type = NavType.IntType })
        ) { backStackEntry ->
            val attemptId = backStackEntry.arguments?.getInt("attemptId") ?: 1
            ResultScreen(attemptId = attemptId, navController = navController)
        }
        composable(Screen.TeacherDashboard.route) {
            PlaceholderScreen(title = "Teacher Dashboard (CRUD)")
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}