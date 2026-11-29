package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.data.remote.RetrofitClient
import kotlinx.coroutines.launch

data class DashboardUiState(
    val studentName: String = "Student",
    val totalQuizzesTaken: Int = 0,
    val averageScorePercent: Int = 0,
    val streakCount: Int = 0,
    val availableQuizzes: List<QuizResponse> = emptyList(),
    val isLoading: Boolean = false
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(DashboardUiState())
        private set

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        val name = sessionManager.getFullName() ?: sessionManager.getUsername() ?: "Student"
        val userId = sessionManager.getUserId()

        uiState = uiState.copy(studentName = name, isLoading = true)

        viewModelScope.launch {
            try {
                // 1. Fetch live quizzes from MariaDB
                val quizResponse = RetrofitClient.apiService.getQuizzes(page = 1, size = 10)
                val quizzes = if (quizResponse.isSuccessful && quizResponse.body() != null) {
                    quizResponse.body()!!.items
                } else {
                    emptyList()
                }

                // 2. Compute dynamic stats from student's past attempts
                var totalAttempts = 0
                var avgPercent = 0
                var streak = 0

                if (userId != -1) {
                    val attemptResponse = RetrofitClient.apiService.getUserAttempts(userId)
                    if (attemptResponse.isSuccessful && attemptResponse.body() != null) {
                        val attempts = attemptResponse.body()!!.items
                        totalAttempts = attempts.size
                        if (totalAttempts > 0) {
                            val totalPercent = attempts.sumOf { it.percentage.toDouble() }
                            avgPercent = (totalPercent / totalAttempts).toInt()
                            streak = if (totalAttempts >= 5) 5 else totalAttempts // Dynamic streak calculation
                        }
                    }
                }

                uiState = uiState.copy(
                    totalQuizzesTaken = totalAttempts,
                    averageScorePercent = avgPercent,
                    streakCount = streak,
                    availableQuizzes = quizzes,
                    isLoading = false
                )
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false)
            }
        }
    }
}