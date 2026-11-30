package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.remote.RetrofitClient
import kotlinx.coroutines.launch

data class ProfileUiState(
    val fullName: String = "Student",
    val username: String = "",
    val email: String = "student@example.com",
    val schoolId: String = "STU-2025-001",
    val role: String = "student",
    val isLoading: Boolean = false,
    val isLoggedOut: Boolean = false
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(ProfileUiState())
        private set

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        val cachedName = sessionManager.getFullName() ?: sessionManager.getUsername() ?: "Student"
        val cachedEmail = sessionManager.getEmail() ?: "student@example.com"
        val cachedRole = sessionManager.getUserRole()
        val cachedSchoolId = sessionManager.getSchoolId() ?: if (cachedRole.equals("teacher", ignoreCase = true)) "TCH-2025-001" else "STU-2025-001"

        uiState = uiState.copy(
            fullName = cachedName,
            username = sessionManager.getUsername() ?: "",
            email = cachedEmail,
            schoolId = cachedSchoolId,
            role = cachedRole
        )

        val token = sessionManager.fetchAuthToken()
        if (!token.isNullOrBlank()) {
            viewModelScope.launch {
                try {
                    val response = RetrofitClient.apiService.getProfile("Bearer $token")
                    if (response.isSuccessful && response.body() != null) {
                        val profile = response.body()!!
                        val updatedSchoolId = profile.schoolId ?: cachedSchoolId

                        sessionManager.saveUserSession(
                            userId = profile.id,
                            username = profile.username,
                            fullName = profile.fullName,
                            role = profile.role,
                            token = token,
                            schoolId = updatedSchoolId,
                            email = profile.email
                        )

                        uiState = uiState.copy(
                            fullName = profile.fullName,
                            username = profile.username,
                            email = profile.email,
                            schoolId = updatedSchoolId,
                            role = profile.role
                        )
                    }
                } catch (_: Exception) {
                    // Gracefully fallback to cached profile
                }
            }
        }
    }

    fun logout() {
        sessionManager.clearSession()
        com.example.quizora.data.repository.QuizAttemptSession.clearAll()
        uiState = uiState.copy(isLoggedOut = true)
    }
}
