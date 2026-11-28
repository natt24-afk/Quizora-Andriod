package com.example.quizora.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Welcome.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // We will replace these placeholder Boxes with our real Composable screens in Phase 3!
        composable(Screen.Welcome.route) {
            PlaceholderScreen(title = "Welcome Screen (Screen 2)")
        }
        composable(Screen.SignIn.route) {
            PlaceholderScreen(title = "Sign In Screen (Screen 3)")
        }
        composable(Screen.SignUp.route) {
            PlaceholderScreen(title = "Sign Up Screen (Screen 4)")
        }
        composable(Screen.Home.route) {
            PlaceholderScreen(title = "Home Dashboard (Screen 6)")
        }
        composable(Screen.BrowseQuizzes.route) {
            PlaceholderScreen(title = "Browse Quizzes (Screen 7)")
        }
        composable(Screen.History.route) {
            PlaceholderScreen(title = "Quiz History (Screen 11)")
        }
        composable(Screen.Profile.route) {
            PlaceholderScreen(title = "Profile (Screen 12)")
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