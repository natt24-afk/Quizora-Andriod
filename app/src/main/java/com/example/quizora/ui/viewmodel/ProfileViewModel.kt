package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.models.UserUpdateRequest
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.remote.parseApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ProfileUiState(
    val userId: Int = -1,
    val fullName: String = "Student",
    val username: String = "",
    val email: String = "student@example.com",
    val schoolId: String = "STU-2025-001",
    val role: String = "student",
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val isLoggedOut: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(ProfileUiState())
        private set

    init {
        loadUserProfile()
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun loadUserProfile() {
        val cachedUserId = sessionManager.getUserId()
        val cachedName = sessionManager.getFullName() ?: sessionManager.getUsername() ?: "Student"
        val cachedEmail = sessionManager.getEmail() ?: "student@example.com"
        val cachedRole = sessionManager.getUserRole()
        val cachedSchoolId = sessionManager.getSchoolId() ?: if (cachedRole.equals("teacher", ignoreCase = true)) "TCH-2025-001" else "STU-2025-001"

        uiState = uiState.copy(
            userId = cachedUserId,
            fullName = cachedName,
            username = sessionManager.getUsername() ?: "",
            email = cachedEmail,
            schoolId = cachedSchoolId,
            role = cachedRole
        )

        val token = sessionManager.fetchAuthToken()
        if (!token.isNullOrBlank()) {
            viewModelScope.launch(Dispatchers.IO) {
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

                        withContext(Dispatchers.Main) {
                            uiState = uiState.copy(
                                userId = profile.id,
                                fullName = profile.fullName,
                                username = profile.username,
                                email = profile.email,
                                schoolId = updatedSchoolId,
                                role = profile.role
                            )
                        }
                    }
                } catch (_: Exception) {
                    // Gracefully fallback to cached profile
                }
            }
        }
    }

    fun updateProfile(fullName: String, email: String, schoolId: String?) {
        val uid = uiState.userId
        val token = sessionManager.fetchAuthToken() ?: return
        if (uid <= 0) return

        uiState = uiState.copy(isUpdating = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.updateUser(
                    userId = uid,
                    request = UserUpdateRequest(
                        fullName = fullName.trim(),
                        email = email.trim(),
                        schoolId = schoolId?.trim()?.ifBlank { null }
                    )
                )
                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful && resp.body() != null) {
                        val updated = resp.body()!!
                        val displaySchoolId = updated.schoolId ?: uiState.schoolId
                        sessionManager.saveUserSession(
                            userId = updated.id,
                            username = updated.username,
                            fullName = updated.fullName,
                            role = updated.role,
                            token = token,
                            schoolId = updated.schoolId,
                            email = updated.email
                        )
                        uiState = uiState.copy(
                            fullName = updated.fullName,
                            email = updated.email,
                            schoolId = displaySchoolId,
                            isUpdating = false,
                            successMessage = "Profile updated successfully!"
                        )
                    } else {
                        uiState = uiState.copy(
                            isUpdating = false,
                            errorMessage = parseApiError(resp.errorBody(), "Failed to update profile.")
                        )
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isUpdating = false,
                        errorMessage = "Network error while updating profile."
                    )
                }
            }
        }
    }

    fun changePassword(newPassword: String) {
        val uid = uiState.userId
        if (uid <= 0) return

        uiState = uiState.copy(isUpdating = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.updateUser(
                    userId = uid,
                    request = UserUpdateRequest(password = newPassword)
                )
                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful) {
                        uiState = uiState.copy(
                            isUpdating = false,
                            successMessage = "Password changed successfully!"
                        )
                    } else {
                        uiState = uiState.copy(
                            isUpdating = false,
                            errorMessage = parseApiError(resp.errorBody(), "Failed to change password.")
                        )
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isUpdating = false,
                        errorMessage = "Network error while changing password."
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                RetrofitClient.apiService.logout()
            } catch (_: Exception) {
            }
            withContext(Dispatchers.Main) {
                sessionManager.clearSession()
                uiState = uiState.copy(isLoggedOut = true)
            }
        }
    }
}
