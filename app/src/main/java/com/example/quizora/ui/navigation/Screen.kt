package com.example.quizora.ui.navigation

sealed class Screen(val route: String) {
    // Auth & Onboarding Flow (Screens 1 to 4)
    object Splash : Screen("splash_screen")
    object Welcome : Screen("welcome_screen")
    object SignIn : Screen("signin_screen")
    object SignUp : Screen("signup_screen")

    // Main App Navigation (Bottom Bar Screens: 6, 7, 11, 12)
    object Home : Screen("home_screen")
    object BrowseQuizzes : Screen("browse_quizzes_screen")
    object History : Screen("history_screen")
    object Profile : Screen("profile_screen")

    // Quiz Execution Flow (Screens 8, 9, 10)
    object QuizAttempt : Screen("quiz_attempt_screen/{quizId}") {
        fun createRoute(quizId: Int) = "quiz_attempt_screen/$quizId"
    }
    object QuizTaking : Screen("quiz_taking_screen/{attemptId}") {
        fun createRoute(attemptId: Int) = "quiz_taking_screen/$attemptId"
    }
    object Result : Screen("result_screen/{attemptId}") {
        fun createRoute(attemptId: Int) = "result_screen/$attemptId"
    }

    // Teacher / Admin Management Portal (CRUD)
    object TeacherDashboard : Screen("teacher_dashboard_screen")
    object CreateEditQuiz : Screen("create_edit_quiz_screen?quizId={quizId}") {
        fun createRoute(quizId: Int? = null) = if (quizId != null) "create_edit_quiz_screen?quizId=$quizId" else "create_edit_quiz_screen"
    }
}