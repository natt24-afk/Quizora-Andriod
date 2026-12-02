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

data class TeacherProfileUiState(
    val userId: Int = -1,
    val fullName: String = "Teacher",
    val username: String = "",
    val email: String = "",
    val schoolId: String = "",
    val role: String = "teacher",
    val isUpdating: Boolean = false,
    val isLoggedOut: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class TeacherProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(TeacherProfileUiState())
        private set

    init {
        loadProfile()
    }

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, successMessage = null)
    }

    fun loadProfile() {
        uiState = uiState.copy(
            userId = sessionManager.getUserId(),
            fullName = sessionManager.getFullName() ?: sessionManager.getUsername() ?: "Teacher",
            username = sessionManager.getUsername() ?: "",
            email = sessionManager.getEmail() ?: "",
            schoolId = sessionManager.getSchoolId() ?: "",
            role = sessionManager.getUserRole()
        )

        val token = sessionManager.fetchAuthToken() ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.getProfile("Bearer $token")
                if (resp.isSuccessful && resp.body() != null) {
                    val p = resp.body()!!
                    sessionManager.saveUserSession(
                        userId = p.id,
                        username = p.username,
                        fullName = p.fullName,
                        role = p.role,
                        token = token,
                        schoolId = p.schoolId,
                        email = p.email
                    )
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(
                            userId = p.id,
                            fullName = p.fullName,
                            username = p.username,
                            email = p.email,
                            schoolId = p.schoolId ?: "",
                            role = p.role
                        )
                    }
                }
            } catch (_: Exception) {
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
                            schoolId = updated.schoolId ?: "",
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
            } catch (e: Exception) {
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
            } catch (e: Exception) {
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
