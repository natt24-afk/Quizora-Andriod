package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.QuizoraApplication
import com.example.quizora.data.models.CategoryResponse
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.repository.PublishedQuizCache
import com.example.quizora.data.repository.QuizAttemptSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class BrowseUiState(
    val searchQuery: String = "",
    val categories: List<CategoryResponse> = listOf(
        CategoryResponse(id = -1, name = "All", description = "All subjects"),
        CategoryResponse(id = 9, name = "Math", description = "Mathematics"),
        CategoryResponse(id = 10, name = "Science", description = "Science Quiz"),
        CategoryResponse(id = 11, name = "General", description = "General Knowledge")
    ),
    val selectedCategoryId: Int = -1,
    val quizzes: List<QuizResponse> = emptyList(),
    val questionCounts: Map<Int, Int> = emptyMap(),
    val creatorNames: Map<Int, String> = emptyMap(),
    val completedAttemptIdsByQuiz: Map<Int, Int> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class BrowseViewModel(application: Application) : AndroidViewModel(application) {

    private val appContainer = (application as QuizoraApplication).appContainer
    private val sessionManager = appContainer.sessionManager
    private val repository = appContainer.quizoraRepository

    // Default fast-cache quizzes for 0ms instant render
    private val defaultQuizzes = listOf(
        QuizResponse(
            id = 9,
            title = "Math Basics",
            description = "Fundamental arithmetic and algebra quiz",
            categoryId = 9,
            creatorId = 1,
            timeLimitMinutes = 10,
            passingScore = 70.0f,
            isPublished = true
        ),
        QuizResponse(
            id = 10,
            title = "Science Quiz",
            description = "15 Questions covering physics, chemistry, biology",
            categoryId = 10,
            creatorId = 1,
            timeLimitMinutes = 15,
            passingScore = 70.0f,
            isPublished = true
        ),
        QuizResponse(
            id = 11,
            title = "General Knowledge",
            description = "20 Questions covering world trivia, arts, history",
            categoryId = 11,
            creatorId = 1,
            timeLimitMinutes = 15,
            passingScore = 70.0f,
            isPublished = true
        )
    )

    // Use latest live published quizzes cache if available (prevents flashing drafted quizzes)
    private var cachedAllQuizzes: List<QuizResponse> = PublishedQuizCache.quizzes ?: emptyList()

    var uiState by mutableStateOf(buildInitialState())
        private set

    private var searchJob: Job? = null

    init {
        loadData()
    }

    private fun buildInitialState(): BrowseUiState {
        val userId = sessionManager.getUserId()
        val resolvedCompleted = PublishedQuizCache.resolveCompletedAttempts(
            userId,
            sessionManager.getCompletedQuizAttempts(userId)
        )
        val attemptSynced = userId == -1 ||
            PublishedQuizCache.hasCompletedCacheFor(userId) ||
            resolvedCompleted.isNotEmpty()
        return BrowseUiState(
            categories = PublishedQuizCache.categories ?: BrowseUiState().categories,
            quizzes = PublishedQuizCache.quizzes ?: emptyList(),
            questionCounts = PublishedQuizCache.questionCounts,
            creatorNames = PublishedQuizCache.creatorNames,
            completedAttemptIdsByQuiz = resolvedCompleted,
            isLoading = PublishedQuizCache.quizzes == null || !attemptSynced
        )
    }

    fun loadData() {
        val userId = sessionManager.getUserId()
        val localCompleted = if (userId != -1) {
            QuizAttemptSession.getRecentCompletedAttempts(userId).associate { it.quizId to it.attemptId }
        } else emptyMap()
        val instantCompleted = PublishedQuizCache.resolveCompletedAttempts(
            userId,
            sessionManager.getCompletedQuizAttempts(userId)
        )
        if (instantCompleted.isNotEmpty()) {
            uiState = uiState.copy(completedAttemptIdsByQuiz = instantCompleted)
        }

        viewModelScope.launch(Dispatchers.IO) {
            // Run Category, Quiz, Users, and User Attempts queries in parallel on background thread
            val catDeferred = async {
                try {
                    val resp = RetrofitClient.apiService.getCategories(page = 1, size = 50)
                    if (resp.isSuccessful && resp.body() != null) {
                        val fullList = mutableListOf(CategoryResponse(id = -1, name = "All", description = "All subjects"))
                        fullList.addAll(resp.body()!!.items)
                        fullList
                    } else null
                } catch (_: Exception) { null }
            }

            val quizDeferred = async {
                try {
                    val resp = RetrofitClient.apiService.getQuizzes(
                        page = 1,
                        size = 50,
                        isPublished = true
                    )
                    if (resp.isSuccessful && resp.body() != null) {
                        resp.body()!!.items
                    } else null
                } catch (_: Exception) { null }
            }

            val usersDeferred = async {
                try {
                    val resp = RetrofitClient.apiService.getUsers(page = 1, size = 100)
                    if (resp.isSuccessful && resp.body() != null) {
                        resp.body()!!.items.associate { it.id to it.fullName }
                    } else null
                } catch (_: Exception) { null }
            }

            val attemptsDeferred = async<Map<Int, Int>?> {
                if (userId != -1) {
                    try {
                        val resp = RetrofitClient.apiService.getUserAttempts(userId = userId, page = 1, size = 100)
                        if (resp.isSuccessful && resp.body() != null) {
                            resp.body()!!.items
                                .filter { it.status.equals("completed", ignoreCase = true) }
                                .associate { it.quizId to it.id }
                        } else null
                    } catch (_: Exception) { null }
                } else emptyMap()
            }

            val serverCats = catDeferred.await()
            val serverQuizzes = quizDeferred.await()
            val serverCreators = usersDeferred.await()
            val serverCompleted = attemptsDeferred.await()
            val combinedCompleted = if (serverCompleted != null) {
                (serverCompleted + localCompleted).also {
                    if (userId != -1) {
                        PublishedQuizCache.updateCompletedAttempts(userId, it)
                        sessionManager.saveCompletedQuizAttempts(userId, it)
                    }
                }
            } else {
                instantCompleted
            }

            val countsMap = if (serverQuizzes != null) {
                PublishedQuizCache.fetchQuestionCounts(
                    quizzes = serverQuizzes,
                    fallbackCounts = uiState.questionCounts
                )
            } else {
                uiState.questionCounts
            }

            // Persist/restore Room cache on IO thread
            val roomCats = if (serverCats.isNullOrEmpty()) repository.getCachedCategories() else emptyList()
            val roomQuizzes = if (serverQuizzes == null && cachedAllQuizzes.isEmpty()) repository.getCachedQuizzes() else emptyList()
            if (!serverCats.isNullOrEmpty()) {
                repository.cacheCategories(serverCats)
            }
            if (serverQuizzes != null) {
                val catNameMap = (serverCats ?: uiState.categories).associate { it.id to it.name }
                repository.cacheQuizzes(
                    quizzes = serverQuizzes,
                    questionCounts = countsMap,
                    creatorNames = serverCreators ?: uiState.creatorNames,
                    categoryNames = catNameMap
                )
            }

            withContext(Dispatchers.Main) {
                val updatedCats = when {
                    !serverCats.isNullOrEmpty() -> serverCats
                    roomCats.isNotEmpty() -> listOf(CategoryResponse(id = -1, name = "All", description = "All subjects")) + roomCats
                    else -> uiState.categories
                }
                val updatedCreators = serverCreators ?: uiState.creatorNames
                if (serverQuizzes != null) {
                    cachedAllQuizzes = serverQuizzes
                    PublishedQuizCache.update(
                        quizzes = serverQuizzes,
                        categories = updatedCats,
                        questionCounts = countsMap,
                        creatorNames = updatedCreators
                    )
                    val filtered = filterFallbackList(
                        uiState.searchQuery.trim().ifBlank { null },
                        if (uiState.selectedCategoryId == -1) null else uiState.selectedCategoryId
                    )
                    uiState = uiState.copy(
                        categories = updatedCats,
                        quizzes = filtered,
                        questionCounts = countsMap,
                        creatorNames = updatedCreators,
                        completedAttemptIdsByQuiz = combinedCompleted,
                        isLoading = false
                    )
                } else {
                    val roomCreators = if (roomQuizzes.isNotEmpty()) roomQuizzes.associate { it.creatorId to it.creatorName } else emptyMap()
                    val roomCounts = if (roomQuizzes.isNotEmpty()) roomQuizzes.associate { it.id to it.questionCount } else emptyMap()
                    val filtered = if (cachedAllQuizzes.isEmpty()) {
                        cachedAllQuizzes = if (roomQuizzes.isNotEmpty()) roomQuizzes.map { it.toModel() } else defaultQuizzes
                        filterFallbackList(
                            uiState.searchQuery.trim().ifBlank { null },
                            if (uiState.selectedCategoryId == -1) null else uiState.selectedCategoryId
                        )
                    } else {
                        uiState.quizzes
                    }
                    uiState = uiState.copy(
                        categories = updatedCats,
                        quizzes = filtered,
                        questionCounts = uiState.questionCounts + roomCounts,
                        creatorNames = updatedCreators + roomCreators,
                        completedAttemptIdsByQuiz = combinedCompleted,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        val catFilter = if (uiState.selectedCategoryId == -1) null else uiState.selectedCategoryId
        val searchFilter = newQuery.trim().ifBlank { null }
        uiState = uiState.copy(
            searchQuery = newQuery,
            quizzes = filterFallbackList(searchFilter, catFilter)
        )

        // Debounce server search
        searchJob?.cancel()
        searchJob = viewModelScope.launch(Dispatchers.IO) {
            delay(250)
            fetchQuizzesFromServer()
        }
    }

    fun onCategorySelect(categoryId: Int) {
        if (uiState.selectedCategoryId != categoryId) {
            val catFilter = if (categoryId == -1) null else categoryId
            val searchFilter = uiState.searchQuery.trim().ifBlank { null }
            uiState = uiState.copy(
                selectedCategoryId = categoryId,
                quizzes = filterFallbackList(searchFilter, catFilter)
            )

            viewModelScope.launch(Dispatchers.IO) {
                fetchQuizzesFromServer()
            }
        }
    }

    private suspend fun fetchQuizzesFromServer() {
        try {
            val catFilter = if (uiState.selectedCategoryId == -1) null else uiState.selectedCategoryId
            val searchFilter = uiState.searchQuery.trim().ifBlank { null }

            val response = RetrofitClient.apiService.getQuizzes(
                page = 1,
                size = 50,
                search = searchFilter,
                categoryId = catFilter,
                isPublished = true
            )

            if (response.isSuccessful && response.body() != null) {
                val items = response.body()!!.items
                val countsMap = PublishedQuizCache.fetchQuestionCounts(
                    quizzes = items,
                    fallbackCounts = uiState.questionCounts
                )
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(
                        quizzes = items,
                        questionCounts = uiState.questionCounts + countsMap,
                        isLoading = false
                    )
                }
            }
        } catch (_: Exception) {
            // Keep local filtered list intact
        }
    }

    private fun filterFallbackList(search: String?, catId: Int?): List<QuizResponse> {
        return cachedAllQuizzes.filter { quiz ->
            val matchesCategory = catId == null || quiz.categoryId == catId ||
                    (catId == -1) ||
                    (quiz.title.contains("Math", ignoreCase = true) && (catId == 8 || catId == 9)) ||
                    (quiz.title.contains("Science", ignoreCase = true) && catId == 10) ||
                    (quiz.title.contains("General", ignoreCase = true) && catId == 11)

            val matchesSearch = search == null || quiz.title.contains(search, ignoreCase = true) ||
                    (quiz.description?.contains(search, ignoreCase = true) == true)

            matchesCategory && matchesSearch
        }
    }
}
