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
    object TeacherManageQuizzes : Screen("teacher_manage_quizzes_screen")
    object TeacherQuizDetails : Screen("teacher_quiz_details_screen/{quizId}") {
        fun createRoute(quizId: Int) = "teacher_quiz_details_screen/$quizId"
    }
    object CreateEditQuiz : Screen("create_edit_quiz_screen?quizId={quizId}") {
        fun createRoute(quizId: Int? = null) =
            if (quizId != null) "create_edit_quiz_screen?quizId=$quizId" else "create_edit_quiz_screen"
    }
    object TeacherManageQuestions : Screen("teacher_manage_questions_screen?quizId={quizId}") {
        fun createRoute(quizId: Int? = null) =
            if (quizId != null) "teacher_manage_questions_screen?quizId=$quizId" else "teacher_manage_questions_screen"
    }
    object TeacherAddEditQuestion : Screen("teacher_add_edit_question_screen/{quizId}?questionId={questionId}") {
        fun createRoute(quizId: Int, questionId: Int? = null) =
            if (questionId != null) {
                "teacher_add_edit_question_screen/$quizId?questionId=$questionId"
            } else {
                "teacher_add_edit_question_screen/$quizId"
            }
    }
    object TeacherStudents : Screen("teacher_students_screen")
    object TeacherStudentDetails : Screen("teacher_student_details_screen/{studentId}") {
        fun createRoute(studentId: Int) = "teacher_student_details_screen/$studentId"
    }
    object TeacherStudentResults : Screen("teacher_student_results_screen?studentId={studentId}") {
        fun createRoute(studentId: Int? = null) =
            if (studentId != null) "teacher_student_results_screen?studentId=$studentId" else "teacher_student_results_screen"
    }
    object TeacherProfile : Screen("teacher_profile_screen")
}