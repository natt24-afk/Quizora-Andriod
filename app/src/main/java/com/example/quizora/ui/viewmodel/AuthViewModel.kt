package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.repository.QuizAttemptSession
import kotlinx.coroutines.launch
import org.json.JSONObject

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val loggedInRole: String? = null,
    val isRegistered: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(AuthUiState())
        private set

    fun signIn(username: String, password: String) {
        val trimmedUser = username.trim()
        if (trimmedUser.isEmpty() || password.isEmpty()) {
            uiState = uiState.copy(errorMessage = "Please enter both username and password.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val response = RetrofitClient.apiService.login(
                    username = trimmedUser,
                    password = password
                )

                if (response.isSuccessful && response.body() != null) {
                    val tokenBody = response.body()!!
                    var fullName = tokenBody.username
                    var schoolId: String? = null

                    try {
                        val profileResp = RetrofitClient.apiService.getProfile(
                            bearerToken = "Bearer ${tokenBody.accessToken}"
                        )
                        if (profileResp.isSuccessful && profileResp.body() != null) {
                            val profile = profileResp.body()!!
                            fullName = profile.fullName
                            schoolId = profile.schoolId
                        }
                    } catch (_: Exception) {}

                    sessionManager.saveUserSession(
                        userId = tokenBody.userId,
                        username = tokenBody.username,
                        fullName = fullName,
                        role = tokenBody.role,
                        token = tokenBody.accessToken,
                        schoolId = schoolId
                    )

                    // Ensure newly logged in user starts with a completely fresh in-memory session
                    QuizAttemptSession.clearAll()

                    uiState = uiState.copy(
                        isLoading = false,
                        loggedInRole = tokenBody.role
                    )
                } else {
                    val errorJson = response.errorBody()?.string()
                    val detail = try {
                        JSONObject(errorJson ?: "").optString("detail", "")
                    } catch (_: Exception) { "" }
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = detail.ifBlank { "Invalid username or password." }
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = "Cannot connect to server. Check Wi-Fi and FastAPI server."
                )
            }
        }
    }

    fun signUp(
        fullName: String,
        email: String,
        username: String,
        password: String,
        role: String,
        schoolId: String? = null
    ) {
        if (fullName.isBlank() || email.isBlank() || username.isBlank() || password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Please fill in all required fields.")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null, successMessage = null)
            try {
                val requestMap = mutableMapOf(
                    "full_name" to fullName.trim(),
                    "email" to email.trim(),
                    "username" to username.trim(),
                    "password" to password,
                    "role" to role.lowercase()
                )
                if (!schoolId.isNullOrBlank()) {
                    requestMap["school_id"] = schoolId.trim()
                }

                val response = RetrofitClient.apiService.register(requestMap)
                if (response.isSuccessful) {
                    signIn(username.trim(), password)
                } else {
                    val errorJson = response.errorBody()?.string()
                    val detail = try {
                        JSONObject(errorJson ?: "").optString("detail", "")
                    } catch (_: Exception) { "" }
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = detail.ifBlank { "Registration failed (Code ${response.code()})." }
                    )
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = "Cannot connect to server. Check connection."
                )
            }
        }
    }

    fun clearError() {
        uiState = uiState.copy(errorMessage = null)
    }

    fun resetLoginState() {
        uiState = uiState.copy(loggedInRole = null, isRegistered = false)
    }
}