package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.models.ChoiceCreateRequest
import com.example.quizora.data.models.QuestionCreateRequest
import com.example.quizora.data.models.QuestionDetailResponse
import com.example.quizora.data.models.QuestionUpdateRequest
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.remote.parseApiError
import com.example.quizora.data.repository.PublishedQuizCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class TeacherQuestionUiState(
    val quizzes: List<QuizResponse> = emptyList(),
    val selectedQuizId: Int? = null,
    val selectedQuizTitle: String = "",
    val allQuestions: List<QuestionDetailResponse> = emptyList(),
    val filteredQuestions: List<QuestionDetailResponse> = emptyList(),
    val editingQuestion: QuestionDetailResponse? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null,
    val actionSuccessMessage: String? = null
)

class TeacherQuestionViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(TeacherQuestionUiState())
        private set

    fun clearStatusMessages() {
        uiState = uiState.copy(
            errorMessage = null,
            actionSuccessMessage = null,
            isSaved = false
        )
    }

    fun initializeForManage(initialQuizId: Int?) {
        uiState = uiState.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val quizzesResp = RetrofitClient.apiService.getQuizzes(
                    page = 1,
                    size = 100,
                    isPublished = null
                )
                val quizList = if (quizzesResp.isSuccessful) {
                    quizzesResp.body()?.items.orEmpty()
                } else {
                    emptyList()
                }

                val activeQuizId = when {
                    initialQuizId != null && initialQuizId > 0 -> initialQuizId
                    uiState.selectedQuizId != null -> uiState.selectedQuizId
                    else -> quizList.firstOrNull()?.id
                }

                val activeTitle = quizList.find { it.id == activeQuizId }?.title ?: ""

                val questions = if (activeQuizId != null) {
                    val qResp = RetrofitClient.apiService.getQuizQuestions(activeQuizId)
                    if (qResp.isSuccessful) qResp.body().orEmpty() else emptyList()
                } else {
                    emptyList()
                }

                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        quizzes = quizList,
                        selectedQuizId = activeQuizId,
                        selectedQuizTitle = activeTitle,
                        allQuestions = questions,
                        isLoading = false,
                        errorMessage = if (!quizzesResp.isSuccessful) {
                            parseApiError(quizzesResp.errorBody(), "Could not load quizzes.")
                        } else null
                    )
                    applySearchFilter()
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

    fun selectQuiz(quizId: Int) {
        val quizTitle = uiState.quizzes.find { it.id == quizId }?.title ?: ""
        uiState = uiState.copy(
            selectedQuizId = quizId,
            selectedQuizTitle = quizTitle,
            isLoading = true,
            errorMessage = null
        )

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.getQuizQuestions(quizId)
                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful && resp.body() != null) {
                        uiState = uiState.copy(
                            allQuestions = resp.body()!!,
                            isLoading = false
                        )
                        applySearchFilter()
                    } else {
                        uiState = uiState.copy(
                            allQuestions = emptyList(),
                            filteredQuestions = emptyList(),
                            isLoading = false,
                            errorMessage = parseApiError(resp.errorBody(), "Failed to load questions.")
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = "Network error while loading questions."
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        applySearchFilter()
    }

    private fun applySearchFilter() {
        val q = uiState.searchQuery.trim()
        val filtered = if (q.isEmpty()) {
            uiState.allQuestions
        } else {
            uiState.allQuestions.filter { item ->
                item.questionText.contains(q, ignoreCase = true) ||
                    item.choices.any { it.choiceText.contains(q, ignoreCase = true) }
            }
        }
        uiState = uiState.copy(filteredQuestions = filtered)
    }

    fun loadQuestionForEdit(quizId: Int, questionId: Int?) {
        uiState = uiState.copy(
            selectedQuizId = quizId,
            isLoading = true,
            isSaved = false,
            errorMessage = null
        )

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val (quizResp, listResp) = coroutineScope {
                    val qz = async { RetrofitClient.apiService.getQuizById(quizId) }
                    val qs = async { RetrofitClient.apiService.getQuizQuestions(quizId) }
                    qz.await() to qs.await()
                }

                val quizTitle = if (quizResp.isSuccessful) quizResp.body()?.title ?: "" else ""
                val existingList = if (listResp.isSuccessful) listResp.body().orEmpty() else emptyList()
                val found = if (questionId != null) existingList.find { it.id == questionId } else null

                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        selectedQuizId = quizId,
                        selectedQuizTitle = quizTitle,
                        allQuestions = existingList,
                        editingQuestion = found,
                        isLoading = false
                    )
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

    fun saveQuestion(
        quizId: Int,
        questionId: Int?,
        questionText: String,
        questionType: String,
        points: Float,
        choices: List<ChoiceCreateRequest>
    ) {
        val token = sessionManager.fetchAuthToken()
        if (token.isNullOrBlank()) {
            uiState = uiState.copy(errorMessage = "Session expired. Please sign in again.")
            return
        }

        uiState = uiState.copy(isSaving = true, errorMessage = null, isSaved = false)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = if (questionId != null) {
                    RetrofitClient.apiService.updateQuestion(
                        bearerToken = "Bearer $token",
                        questionId = questionId,
                        request = QuestionUpdateRequest(
                            questionText = questionText.trim(),
                            questionType = questionType,
                            points = points,
                            choices = choices
                        )
                    )
                } else {
                    val nextOrder = (uiState.allQuestions.maxOfOrNull { it.orderNum } ?: 0) + 1
                    RetrofitClient.apiService.createQuestion(
                        bearerToken = "Bearer $token",
                        request = QuestionCreateRequest(
                            quizId = quizId,
                            questionText = questionText.trim(),
                            questionType = questionType,
                            points = points,
                            orderNum = nextOrder,
                            choices = choices
                        )
                    )
                }

                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful) {
                        PublishedQuizCache.clear()
                        uiState = uiState.copy(
                            isSaving = false,
                            isSaved = true,
                            actionSuccessMessage = if (questionId != null) {
                                "Question updated!"
                            } else {
                                "Question added!"
                            }
                        )
                    } else {
                        uiState = uiState.copy(
                            isSaving = false,
                            errorMessage = parseApiError(resp.errorBody(), "Failed to save question.")
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = "Network error: ${e.localizedMessage ?: "Unable to save question"}"
                    )
                }
            }
        }
    }

    fun deleteQuestion(questionId: Int) {
        val token = sessionManager.fetchAuthToken() ?: return
        uiState = uiState.copy(errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.deleteQuestion("Bearer $token", questionId)
                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful) {
                        PublishedQuizCache.clear()
                        val updated = uiState.allQuestions.filterNot { it.id == questionId }
                        uiState = uiState.copy(
                            allQuestions = updated,
                            actionSuccessMessage = "Question deleted."
                        )
                        applySearchFilter()
                    } else {
                        uiState = uiState.copy(
                            errorMessage = parseApiError(resp.errorBody(), "Failed to delete question.")
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(errorMessage = "Network error while deleting question.")
                }
            }
        }
    }
}
