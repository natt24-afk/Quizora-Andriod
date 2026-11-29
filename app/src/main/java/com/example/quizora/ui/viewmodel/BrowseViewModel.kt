package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.models.CategoryResponse
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class BrowseUiState(
    val searchQuery: String = "",
    val categories: List<CategoryResponse> = listOf(
        CategoryResponse(id = -1, name = "All", description = "All subjects"),
        CategoryResponse(id = 8, name = "Math", description = "Mathematics"),
        CategoryResponse(id = 10, name = "Science", description = "Science Quiz"),
        CategoryResponse(id = 11, name = "General", description = "General Knowledge")
    ),
    val selectedCategoryId: Int = -1,
    val quizzes: List<QuizResponse> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class BrowseViewModel(application: Application) : AndroidViewModel(application) {

    // Default fast-cache quizzes for 0ms instant render
    private val defaultQuizzes = listOf(
        QuizResponse(
            id = 9,
            title = "Math Basics",
            description = "Fundamental arithmetic and algebra quiz",
            categoryId = 8,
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

    // Pre-populate with defaultQuizzes so UI shows immediately without spinner delay
    var uiState by mutableStateOf(BrowseUiState(quizzes = defaultQuizzes, isLoading = false))
        private set

    private var searchJob: Job? = null

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch(Dispatchers.IO) {
            // Run Category and Quiz queries in parallel on background thread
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
                    val catFilter = if (uiState.selectedCategoryId == -1) null else uiState.selectedCategoryId
                    val searchFilter = uiState.searchQuery.trim().ifBlank { null }
                    val resp = RetrofitClient.apiService.getQuizzes(
                        page = 1,
                        size = 50,
                        search = searchFilter,
                        categoryId = catFilter,
                        isPublished = true
                    )
                    if (resp.isSuccessful && resp.body() != null && resp.body()!!.items.isNotEmpty()) {
                        resp.body()!!.items
                    } else null
                } catch (_: Exception) { null }
            }

            val serverCats = catDeferred.await()
            val serverQuizzes = quizDeferred.await()

            withContext(Dispatchers.Main) {
                if (serverCats != null && serverCats.isNotEmpty()) {
                    uiState = uiState.copy(categories = serverCats)
                }
                if (serverQuizzes != null && serverQuizzes.isNotEmpty()) {
                    uiState = uiState.copy(quizzes = serverQuizzes, isLoading = false)
                }
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        uiState = uiState.copy(searchQuery = newQuery)
        // Immediately filter locally so UI feels instantaneous
        filterLocalQuizzes()

        // Debounce server search
        searchJob?.cancel()
        searchJob = viewModelScope.launch(Dispatchers.IO) {
            delay(250)
            fetchQuizzesFromServer()
        }
    }

    fun onCategorySelect(categoryId: Int) {
        if (uiState.selectedCategoryId != categoryId) {
            uiState = uiState.copy(selectedCategoryId = categoryId)
            // Immediately filter locally for 0ms lag
            filterLocalQuizzes()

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

            if (response.isSuccessful && response.body() != null && response.body()!!.items.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    uiState = uiState.copy(quizzes = response.body()!!.items, isLoading = false)
                }
            }
        } catch (_: Exception) {
            // Keep local filtered list intact
        }
    }

    private fun filterLocalQuizzes() {
        val catFilter = if (uiState.selectedCategoryId == -1) null else uiState.selectedCategoryId
        val searchFilter = uiState.searchQuery.trim().ifBlank { null }
        uiState = uiState.copy(quizzes = filterFallbackList(searchFilter, catFilter))
    }

    private fun filterFallbackList(search: String?, catId: Int?): List<QuizResponse> {
        return defaultQuizzes.filter { quiz ->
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
