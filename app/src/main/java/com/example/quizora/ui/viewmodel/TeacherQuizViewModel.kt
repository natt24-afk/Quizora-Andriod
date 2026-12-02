package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.models.CategoryResponse
import com.example.quizora.data.models.QuestionDetailResponse
import com.example.quizora.data.models.QuizCreateRequest
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.data.models.QuizUpdateRequest
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.remote.parseApiError
import com.example.quizora.data.repository.PublishedQuizCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class QuizPublishFilter(val label: String) {
    ALL("All"),
    PUBLISHED("Published"),
    DRAFT("Draft")
}

data class TeacherQuizUiState(
    val allQuizzes: List<QuizResponse> = emptyList(),
    val filteredQuizzes: List<QuizResponse> = emptyList(),
    val questionCounts: Map<Int, Int> = emptyMap(),
    val categories: List<CategoryResponse> = emptyList(),
    val searchQuery: String = "",
    val publishFilter: QuizPublishFilter = QuizPublishFilter.ALL,
    val selectedQuiz: QuizResponse? = null,
    val selectedQuizQuestions: List<QuestionDetailResponse> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val actionSuccessMessage: String? = null,
    val savedQuizId: Int? = null,
    val isDeleted: Boolean = false
)

class TeacherQuizViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(TeacherQuizUiState())
        private set

    fun clearStatusMessages() {
        uiState = uiState.copy(
            errorMessage = null,
            actionSuccessMessage = null,
            savedQuizId = null,
            isDeleted = false
        )
    }

    fun loadCategoriesAndQuizzes() {
        uiState = uiState.copy(isLoading = uiState.allQuizzes.isEmpty(), errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val (cats, quizzes) = coroutineScope {
                    val catDeferred = async {
                        val resp = RetrofitClient.apiService.getCategories(page = 1, size = 100)
                        if (resp.isSuccessful) resp.body()?.items.orEmpty() else emptyList()
                    }
                    val quizDeferred = async {
                        val resp = RetrofitClient.apiService.getQuizzes(
                            page = 1,
                            size = 100,
                            isPublished = null
                        )
                        if (resp.isSuccessful) resp.body()?.items.orEmpty() else null
                    }
                    catDeferred.await() to quizDeferred.await()
                }

                if (quizzes == null) {
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(
                            categories = cats.ifEmpty { uiState.categories },
                            isLoading = false,
                            errorMessage = "Unable to load quizzes from server."
                        )
                    }
                    return@launch
                }

                val counts = PublishedQuizCache.fetchQuestionCounts(
                    quizzes = quizzes,
                    fallbackCounts = uiState.questionCounts,
                    forceRefresh = true
                )

                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        allQuizzes = quizzes,
                        questionCounts = counts,
                        categories = cats.ifEmpty { uiState.categories },
                        isLoading = false,
                        errorMessage = null
                    )
                    applyFilters()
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

    fun onSearchQueryChange(query: String) {
        uiState = uiState.copy(searchQuery = query)
        applyFilters()
    }

    fun onFilterChange(filter: QuizPublishFilter) {
        uiState = uiState.copy(publishFilter = filter)
        applyFilters()
    }

    private fun applyFilters() {
        val q = uiState.searchQuery.trim()
        val filtered = uiState.allQuizzes.filter { quiz ->
            val matchesFilter = when (uiState.publishFilter) {
                QuizPublishFilter.ALL -> true
                QuizPublishFilter.PUBLISHED -> quiz.isPublished
                QuizPublishFilter.DRAFT -> !quiz.isPublished
            }
            val matchesSearch = q.isEmpty() ||
                quiz.title.contains(q, ignoreCase = true) ||
                (quiz.description?.contains(q, ignoreCase = true) == true)
            matchesFilter && matchesSearch
        }
        uiState = uiState.copy(filteredQuizzes = filtered)
    }

    fun loadCategoriesOnly() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.getCategories(page = 1, size = 100)
                if (resp.isSuccessful && resp.body() != null) {
                    val items = resp.body()!!.items
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(categories = items)
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    fun loadQuizDetails(quizId: Int) {
        uiState = uiState.copy(isLoading = true, errorMessage = null, isDeleted = false)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val (quizResp, questionsResp, catResp) = coroutineScope {
                    val qz = async { RetrofitClient.apiService.getQuizById(quizId) }
                    val qs = async { RetrofitClient.apiService.getQuizQuestions(quizId) }
                    val ct = async { RetrofitClient.apiService.getCategories(page = 1, size = 100) }
                    Triple(qz.await(), qs.await(), ct.await())
                }

                withContext(Dispatchers.Main) {
                    val cats = if (catResp.isSuccessful) catResp.body()?.items.orEmpty() else uiState.categories
                    if (quizResp.isSuccessful && quizResp.body() != null) {
                        val quiz = quizResp.body()!!
                        val questions = if (questionsResp.isSuccessful) questionsResp.body().orEmpty() else emptyList()
                        uiState = uiState.copy(
                            selectedQuiz = quiz,
                            selectedQuizQuestions = questions,
                            categories = cats,
                            isLoading = false
                        )
                    } else {
                        uiState = uiState.copy(
                            categories = cats,
                            isLoading = false,
                            errorMessage = parseApiError(quizResp.errorBody(), "Quiz not found.")
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = "Failed to load quiz details: ${e.localizedMessage ?: "Network error"}"
                    )
                }
            }
        }
    }

    fun createQuiz(
        title: String,
        description: String?,
        categoryId: Int,
        timeLimitMinutes: Int,
        passingScore: Float,
        isPublished: Boolean
    ) {
        val token = sessionManager.fetchAuthToken()
        if (token.isNullOrBlank()) {
            uiState = uiState.copy(errorMessage = "Session expired. Please sign in again.")
            return
        }

        uiState = uiState.copy(isSaving = true, errorMessage = null, savedQuizId = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.createQuiz(
                    bearerToken = "Bearer $token",
                    quiz = QuizCreateRequest(
                        title = title.trim(),
                        description = description?.trim()?.ifBlank { null },
                        categoryId = categoryId,
                        timeLimitMinutes = timeLimitMinutes,
                        passingScore = passingScore,
                        isPublished = isPublished
                    )
                )

                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful && resp.body() != null) {
                        val created = resp.body()!!
                        PublishedQuizCache.clear()
                        uiState = uiState.copy(
                            isSaving = false,
                            savedQuizId = created.id,
                            actionSuccessMessage = "Quiz created successfully!"
                        )
                    } else {
                        uiState = uiState.copy(
                            isSaving = false,
                            errorMessage = parseApiError(resp.errorBody(), "Failed to create quiz.")
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = "Network error: ${e.localizedMessage ?: "Unable to create quiz"}"
                    )
                }
            }
        }
    }

    fun updateQuiz(
        quizId: Int,
        title: String,
        description: String?,
        categoryId: Int,
        timeLimitMinutes: Int,
        passingScore: Float,
        isPublished: Boolean
    ) {
        val token = sessionManager.fetchAuthToken()
        if (token.isNullOrBlank()) {
            uiState = uiState.copy(errorMessage = "Session expired. Please sign in again.")
            return
        }

        uiState = uiState.copy(isSaving = true, errorMessage = null, savedQuizId = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.updateQuiz(
                    bearerToken = "Bearer $token",
                    quizId = quizId,
                    quiz = QuizUpdateRequest(
                        title = title.trim(),
                        description = description?.trim()?.ifBlank { null },
                        categoryId = categoryId,
                        timeLimitMinutes = timeLimitMinutes,
                        passingScore = passingScore,
                        isPublished = isPublished
                    )
                )

                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful && resp.body() != null) {
                        val updated = resp.body()!!
                        PublishedQuizCache.clear()
                        uiState = uiState.copy(
                            isSaving = false,
                            selectedQuiz = updated,
                            savedQuizId = updated.id,
                            actionSuccessMessage = "Quiz updated successfully!"
                        )
                    } else {
                        uiState = uiState.copy(
                            isSaving = false,
                            errorMessage = parseApiError(resp.errorBody(), "Failed to update quiz.")
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = "Network error: ${e.localizedMessage ?: "Unable to update quiz"}"
                    )
                }
            }
        }
    }

    fun toggleQuizPublish(quiz: QuizResponse) {
        val token = sessionManager.fetchAuthToken() ?: return
        val targetState = !quiz.isPublished

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.updateQuiz(
                    bearerToken = "Bearer $token",
                    quizId = quiz.id,
                    quiz = QuizUpdateRequest(isPublished = targetState)
                )
                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful && resp.body() != null) {
                        val updated = resp.body()!!
                        PublishedQuizCache.clear()
                        val updatedList = uiState.allQuizzes.map { if (it.id == updated.id) updated else it }
                        uiState = uiState.copy(
                            allQuizzes = updatedList,
                            selectedQuiz = if (uiState.selectedQuiz?.id == updated.id) updated else uiState.selectedQuiz,
                            actionSuccessMessage = if (targetState) "Quiz published to students!" else "Quiz moved to Draft."
                        )
                        applyFilters()
                    } else {
                        uiState = uiState.copy(
                            errorMessage = parseApiError(resp.errorBody(), "Could not update publish status.")
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(errorMessage = "Failed to update status.")
                }
            }
        }
    }

    fun deleteQuiz(quizId: Int) {
        val token = sessionManager.fetchAuthToken() ?: return
        uiState = uiState.copy(isSaving = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resp = RetrofitClient.apiService.deleteQuiz("Bearer $token", quizId)
                withContext(Dispatchers.Main) {
                    if (resp.isSuccessful) {
                        PublishedQuizCache.clear()
                        val updatedList = uiState.allQuizzes.filterNot { it.id == quizId }
                        uiState = uiState.copy(
                            allQuizzes = updatedList,
                            isSaving = false,
                            isDeleted = true,
                            actionSuccessMessage = "Quiz deleted."
                        )
                        applyFilters()
                    } else {
                        uiState = uiState.copy(
                            isSaving = false,
                            errorMessage = parseApiError(resp.errorBody(), "Failed to delete quiz.")
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        isSaving = false,
                        errorMessage = "Network error while deleting quiz."
                    )
                }
            }
        }
    }
}
