package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.R
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.models.AttemptStartRequest
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.repository.QuizAttemptSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class QuizAttemptUiState(
    val quizId: Int = 9,
    val title: String = "Math Basics",
    val questionCount: Int = 10,
    val timeLimitMinutes: Int = 10,
    val iconRes: Int = R.drawable.math_icon,
    val isLoading: Boolean = false,
    val isStarting: Boolean = false,
    val errorMessage: String? = null
)

class QuizAttemptViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(QuizAttemptUiState())
        private set

    fun initialize(quizId: Int) {
        // 1. Instant 0ms pre-population matching selected subject
        val (defaultTitle, defaultCount, defaultTime, defaultIcon) = when (quizId) {
            10 -> Quadruple("Science Quiz", 15, 15, R.drawable.science_icon)
            11 -> Quadruple("General Knowledge", 20, 15, R.drawable.general_knowledge_icon)
            else -> Quadruple("Math Basics", 10, 10, R.drawable.math_icon)
        }

        // Clean slate for the new quiz to avoid leaking questions from previous subject
        QuizAttemptSession.clearForNewQuiz(quizId, defaultTitle)

        uiState = uiState.copy(
            quizId = quizId,
            title = defaultTitle,
            questionCount = defaultCount,
            timeLimitMinutes = defaultTime,
            iconRes = defaultIcon,
            errorMessage = null
        )

        // 2. Fetch live quiz details asynchronously from MariaDB backend
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getQuizById(quizId)
                if (response.isSuccessful && response.body() != null) {
                    val quiz = response.body()!!
                    val (icon, count, time) = when {
                        quiz.title.contains("Science", ignoreCase = true) -> Triple(R.drawable.science_icon, 15, 15)
                        quiz.title.contains("General", ignoreCase = true) -> Triple(R.drawable.general_knowledge_icon, 20, 15)
                        else -> Triple(R.drawable.math_icon, 10, 10)
                    }
                    withContext(Dispatchers.Main) {
                        QuizAttemptSession.currentQuizTitle = quiz.title
                        uiState = uiState.copy(
                            title = quiz.title,
                            questionCount = count,
                            timeLimitMinutes = time,
                            iconRes = icon
                        )
                    }
                }
            } catch (_: Exception) {
                // Keep instant defaults
            }
        }
    }

    fun startQuiz(onSuccess: (attemptId: Int) -> Unit) {
        val userId = sessionManager.getUserId().let { if (it == -1) 8 else it } // Student ID 8 (mobilestudent1)
        uiState = uiState.copy(isStarting = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val request = AttemptStartRequest(quizId = uiState.quizId, userId = userId)
                val response = RetrofitClient.apiService.startQuiz(request)
                if (response.isSuccessful && response.body() != null) {
                    val attemptBody = response.body()!!
                    QuizAttemptSession.currentAttempt = attemptBody
                    QuizAttemptSession.currentQuizId = uiState.quizId
                    QuizAttemptSession.currentQuizTitle = attemptBody.quizTitle
                    val attemptId = attemptBody.attemptId
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(isStarting = false)
                        onSuccess(attemptId)
                    }
                    return@launch
                }
            } catch (_: Exception) {
                // Network error fallback
            }

            withContext(Dispatchers.Main) {
                uiState = uiState.copy(isStarting = false)
                QuizAttemptSession.currentQuizId = uiState.quizId
                QuizAttemptSession.currentQuizTitle = uiState.title
                // Safe non-colliding attempt ID for local mode (e.g. 9010 for Science Quiz)
                val fallbackAttemptId = 9000 + uiState.quizId
                onSuccess(fallbackAttemptId)
            }
        }
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
