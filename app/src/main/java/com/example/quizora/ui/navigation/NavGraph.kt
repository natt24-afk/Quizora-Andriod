package com.example.quizora.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.quizora.ui.screens.AddEditQuestionScreen
import com.example.quizora.ui.screens.BrowseQuizzesScreen
import com.example.quizora.ui.screens.CreateEditQuizScreen
import com.example.quizora.ui.screens.HistoryScreen
import com.example.quizora.ui.screens.HomeScreen
import com.example.quizora.ui.screens.ManageQuestionsScreen
import com.example.quizora.ui.screens.ManageQuizzesScreen
import com.example.quizora.ui.screens.ProfileScreen
import com.example.quizora.ui.screens.QuizAttemptScreen
import com.example.quizora.ui.screens.QuizTakingScreen
import com.example.quizora.ui.screens.ResultScreen
import com.example.quizora.ui.screens.SignInScreen
import com.example.quizora.ui.screens.SignUpScreen
import com.example.quizora.ui.screens.SplashScreen
import com.example.quizora.ui.screens.TeacherDashboardScreen
import com.example.quizora.ui.screens.TeacherProfileScreen
import com.example.quizora.ui.screens.TeacherQuizDetailsScreen
import com.example.quizora.ui.screens.TeacherStudentDetailsScreen
import com.example.quizora.ui.screens.TeacherStudentResultsScreen
import com.example.quizora.ui.screens.TeacherStudentsScreen
import com.example.quizora.ui.screens.WelcomeScreen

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

        // =============================================================
        // TEACHER / ADMIN PORTAL (CRUD & ANALYTICS)
        // =============================================================
        composable(Screen.TeacherDashboard.route) {
            TeacherDashboardScreen(navController = navController)
        }
        composable(Screen.TeacherManageQuizzes.route) {
            ManageQuizzesScreen(navController = navController)
        }
        composable(
            route = Screen.TeacherQuizDetails.route,
            arguments = listOf(navArgument("quizId") { type = NavType.IntType })
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments?.getInt("quizId") ?: 0
            TeacherQuizDetailsScreen(quizId = quizId, navController = navController)
        }
        composable(
            route = Screen.CreateEditQuiz.route,
            arguments = listOf(
                navArgument("quizId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val quizIdArg = backStackEntry.arguments?.getInt("quizId") ?: -1
            val quizId = if (quizIdArg == -1) null else quizIdArg
            CreateEditQuizScreen(quizId = quizId, navController = navController)
        }
        composable(
            route = Screen.TeacherManageQuestions.route,
            arguments = listOf(
                navArgument("quizId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val quizIdArg = backStackEntry.arguments?.getInt("quizId") ?: -1
            val quizId = if (quizIdArg == -1) null else quizIdArg
            ManageQuestionsScreen(quizId = quizId, navController = navController)
        }
        composable(
            route = Screen.TeacherAddEditQuestion.route,
            arguments = listOf(
                navArgument("quizId") { type = NavType.IntType },
                navArgument("questionId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments?.getInt("quizId") ?: 0
            val questionIdArg = backStackEntry.arguments?.getInt("questionId") ?: -1
            val questionId = if (questionIdArg == -1) null else questionIdArg
            AddEditQuestionScreen(
                quizId = quizId,
                questionId = questionId,
                navController = navController
            )
        }
        composable(Screen.TeacherStudents.route) {
            TeacherStudentsScreen(navController = navController)
        }
        composable(
            route = Screen.TeacherStudentDetails.route,
            arguments = listOf(navArgument("studentId") { type = NavType.IntType })
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getInt("studentId") ?: 0
            TeacherStudentDetailsScreen(studentId = studentId, navController = navController)
        }
        composable(
            route = Screen.TeacherStudentResults.route,
            arguments = listOf(
                navArgument("studentId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val studentIdArg = backStackEntry.arguments?.getInt("studentId") ?: -1
            val studentId = if (studentIdArg == -1) null else studentIdArg
            TeacherStudentResultsScreen(studentId = studentId, navController = navController)
        }
        composable(Screen.TeacherProfile.route) {
            TeacherProfileScreen(navController = navController)
        }
    }
}
