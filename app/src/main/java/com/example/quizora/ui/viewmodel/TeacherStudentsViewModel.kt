package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.data.models.UserResponse
import com.example.quizora.data.models.UserUpdateRequest
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.remote.parseApiError
import com.example.quizora.ui.components.formatIsoDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class StudentResultUiItem(
    val attemptId: Int,
    val quizId: Int,
    val quizTitle: String,
    val studentId: Int,
    val studentName: String,
    val score: Float,
    val maxScore: Float,
    val percentage: Float,
    val isPassed: Boolean,
    val dateLabel: String
)

data class TeacherStudentsUiState(
    val allStudents: List<UserResponse> = emptyList(),
    val filteredStudents: List<UserResponse> = emptyList(),
    val searchQuery: String = "",
    val selectedStudent: UserResponse? = null,
    val allQuizzes: List<QuizResponse> = emptyList(),
    val allResults: List<StudentResultUiItem> = emptyList(),
    val filteredResults: List<StudentResultUiItem> = emptyList(),
    val selectedQuizFilterId: Int? = null,
    val isLoading: Boolean = false,
    val isUpdating: Boolean = false,
    val errorMessage: String? = null,
    val actionSuccessMessage: String? = null
)

class TeacherStudentsViewModel(application: Application) : AndroidViewModel(application) {

    var uiState by mutableStateOf(TeacherStudentsUiState())
        private set

    fun clearMessages() {
        uiState = uiState.copy(errorMessage = null, actionSuccessMessage = null)
    }

    fun loadStudents() {
        uiState = uiState.copy(isLoading = uiState.allStudents.isEmpty(), errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.getUsers(page = 1, size = 100, role = "student")
                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful && resp.body() != null) {
                        val list = resp.body()!!.items
                        uiState = uiState.copy(
                            allStudents = list,
                            isLoading = false,
                            errorMessage = null
                        )
                        applyStudentFilter()
                    } else {
                        uiState = uiState.copy(
                            isLoading = false,
                            errorMessage = parseApiError(resp.errorBody(), "Could not load students.")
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

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        applyStudentFilter()
    }

    private fun applyStudentFilter() {
        val q = uiState.searchQuery.trim()
        val filtered = if (q.isEmpty()) {
            uiState.allStudents
        } else {
            uiState.allStudents.filter { s ->
                s.fullName.contains(q, ignoreCase = true) ||
                    s.email.contains(q, ignoreCase = true) ||
                    s.username.contains(q, ignoreCase = true) ||
                    (s.schoolId?.contains(q, ignoreCase = true) == true)
            }
        }
        uiState = uiState.copy(filteredStudents = filtered)
    }

    fun loadStudentDetails(studentId: Int) {
        uiState = uiState.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.getUserById(studentId)
                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful && resp.body() != null) {
                        uiState = uiState.copy(
                            selectedStudent = resp.body()!!,
                            isLoading = false
                        )
                    } else {
                        uiState = uiState.copy(
                            isLoading = false,
                            errorMessage = parseApiError(resp.errorBody(), "Student not found.")
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = "Network error: ${e.localizedMessage ?: "Connection failed"}"
                    )
                }
            }
        }
    }

    fun toggleStudentActive(student: UserResponse) {
        val nextActive = !student.isActive
        uiState = uiState.copy(isUpdating = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.updateUser(
                    userId = student.id,
                    request = UserUpdateRequest(isActive = nextActive)
                )
                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful && resp.body() != null) {
                        val updated = resp.body()!!
                        uiState = uiState.copy(
                            selectedStudent = updated,
                            allStudents = uiState.allStudents.map { if (it.id == updated.id) updated else it },
                            isUpdating = false,
                            actionSuccessMessage = if (updated.isActive) {
                                "Student account activated."
                            } else {
                                "Student account deactivated."
                            }
                        )
                        applyStudentFilter()
                    } else {
                        uiState = uiState.copy(
                            isUpdating = false,
                            errorMessage = parseApiError(resp.errorBody(), "Could not update student account.")
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isUpdating = false,
                        errorMessage = "Network error while updating account."
                    )
                }
            }
        }
    }

    fun loadResults(studentId: Int?) {
        uiState = uiState.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val quizzesDeferred = async {
                    val resp = RetrofitClient.apiService.getQuizzes(page = 1, size = 100, isPublished = null)
                    if (resp.isSuccessful) resp.body()?.items.orEmpty() else emptyList()
                }

                if (studentId != null) {
                    val studentDeferred = async {
                        val resp = RetrofitClient.apiService.getUserById(studentId)
                        if (resp.isSuccessful) resp.body() else null
                    }
                    val attemptsDeferred = async {
                        val resp = RetrofitClient.apiService.getUserAttempts(userId = studentId, page = 1, size = 100)
                        if (resp.isSuccessful) resp.body()?.items.orEmpty() else emptyList()
                    }

                    val quizzes = quizzesDeferred.await()
                    val student = studentDeferred.await()
                    val attempts = attemptsDeferred.await()
                    val quizTitles = quizzes.associate { it.id to it.title }

                    val mapped = attempts
                        .filter { it.status.equals("completed", ignoreCase = true) }
                        .map { att ->
                            StudentResultUiItem(
                                attemptId = att.id,
                                quizId = att.quizId,
                                quizTitle = att.quizTitle ?: quizTitles[att.quizId] ?: "Quiz #${att.quizId}",
                                studentId = att.userId,
                                studentName = student?.fullName ?: "Student",
                                score = att.score,
                                maxScore = att.maxPossibleScore,
                                percentage = att.percentage,
                                isPassed = att.isPassed,
                                dateLabel = formatIsoDate(att.completedAt ?: att.startedAt)
                            )
                        }

                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(
                            selectedStudent = student,
                            allQuizzes = quizzes,
                            allResults = mapped,
                            isLoading = false
                        )
                        applyQuizFilter()
                    }
                } else {
                    val studentsDeferred = async {
                        val resp = RetrofitClient.apiService.getUsers(page = 1, size = 100, role = "student")
                        if (resp.isSuccessful) resp.body()?.items.orEmpty() else emptyList()
                    }
                    val quizzes = quizzesDeferred.await()
                    val students = studentsDeferred.await()
                    val quizTitles = quizzes.associate { it.id to it.title }

                    val allAttempts = coroutineScope {
                        students.map { st ->
                            async {
                                val aResp = try {
                                    RetrofitClient.apiService.getUserAttempts(userId = st.id, page = 1, size = 50)
                                } catch (_: Exception) {
                                    null
                                }
                                val list = if (aResp?.isSuccessful == true) aResp.body()?.items.orEmpty() else emptyList()
                                list.filter { it.status.equals("completed", ignoreCase = true) }
                                    .map { att ->
                                        StudentResultUiItem(
                                            attemptId = att.id,
                                            quizId = att.quizId,
                                            quizTitle = att.quizTitle ?: quizTitles[att.quizId] ?: "Quiz #${att.quizId}",
                                            studentId = st.id,
                                            studentName = st.fullName,
                                            score = att.score,
                                            maxScore = att.maxPossibleScore,
                                            percentage = att.percentage,
                                            isPassed = att.isPassed,
                                            dateLabel = formatIsoDate(att.completedAt ?: att.startedAt)
                                        )
                                    }
                            }
                        }.awaitAll().flatten().sortedByDescending { it.attemptId }
                    }

                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(
                            selectedStudent = null,
                            allQuizzes = quizzes,
                            allResults = allAttempts,
                            isLoading = false
                        )
                        applyQuizFilter()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = "Network error: ${e.localizedMessage ?: "Unable to load results"}"
                    )
                }
            }
        }
    }

    fun onQuizFilterChange(quizId: Int?) {
        uiState = uiState.copy(selectedQuizFilterId = quizId)
        applyQuizFilter()
    }

    private fun applyQuizFilter() {
        val filterId = uiState.selectedQuizFilterId
        val filtered = if (filterId == null) {
            uiState.allResults
        } else {
            uiState.allResults.filter { it.quizId == filterId }
        }
        uiState = uiState.copy(filteredResults = filtered)
    }
}
