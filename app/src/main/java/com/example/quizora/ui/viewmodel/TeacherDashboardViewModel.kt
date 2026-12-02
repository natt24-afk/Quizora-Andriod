package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.models.RecentActivityItem
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.remote.parseApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class TeacherDashboardUiState(
    val teacherName: String = "Teacher",
    val totalQuizzes: Int = 0,
    val totalStudents: Int = 0,
    val passingRatePercentage: Float = 0f,
    val recentActivity: List<RecentActivityItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class TeacherDashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(TeacherDashboardUiState())
        private set

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        val rawName = sessionManager.getFullName()
            ?: sessionManager.getUsername()
            ?: "Teacher"
        val firstName = rawName.trim().split(" ").firstOrNull()?.ifBlank { "Teacher" } ?: "Teacher"

        uiState = uiState.copy(teacherName = firstName, isLoading = uiState.recentActivity.isEmpty())

        val token = sessionManager.fetchAuthToken()
        if (token.isNullOrBlank()) {
            uiState = uiState.copy(isLoading = false, errorMessage = "Not authenticated.")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getTeacherDashboard("Bearer $token")
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val body = response.body()!!
                        uiState = uiState.copy(
                            totalQuizzes = body.totalQuizzes,
                            totalStudents = body.totalStudents,
                            passingRatePercentage = body.passingRatePercentage,
                            recentActivity = body.recentActivity,
                            isLoading = false,
                            errorMessage = null
                        )
                    } else {
                        uiState = uiState.copy(
                            isLoading = false,
                            errorMessage = parseApiError(response.errorBody(), "Could not load dashboard metrics.")
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = "Network error: ${e.localizedMessage ?: "Unable to connect"}"
                    )
                }
            }
        }
    }
}
