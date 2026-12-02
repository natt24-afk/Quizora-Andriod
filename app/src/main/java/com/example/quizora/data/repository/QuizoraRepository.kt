package com.example.quizora.data.repository

import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.local.db.CachedCategoryEntity
import com.example.quizora.data.local.db.CachedHistoryEntity
import com.example.quizora.data.local.db.CachedQuizEntity
import com.example.quizora.data.local.db.QuizoraDao
import com.example.quizora.data.models.CategoryResponse
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.data.remote.QuizoraApiService
import com.example.quizora.ui.viewmodel.HistoryItemUiModel

/**
 * Central Repository coordinating remote FastAPI calls with local Room persistence.
 */
class QuizoraRepository(
    val apiService: QuizoraApiService,
    private val dao: QuizoraDao,
    val sessionManager: SessionManager
) {
    suspend fun getCachedQuizzes(): List<CachedQuizEntity> = try {
        dao.getAllQuizzes()
    } catch (_: Exception) {
        emptyList()
    }

    suspend fun cacheQuizzes(
        quizzes: List<QuizResponse>,
        questionCounts: Map<Int, Int>,
        creatorNames: Map<Int, String>,
        categoryNames: Map<Int, String>
    ) {
        try {
            val entities = quizzes.map { quiz ->
                CachedQuizEntity.fromModel(
                    quiz = quiz,
                    questionCount = questionCounts[quiz.id] ?: 0,
                    creatorName = creatorNames[quiz.creatorId] ?: "",
                    categoryName = categoryNames[quiz.categoryId] ?: ""
                )
            }
            dao.replaceQuizzes(entities)
        } catch (_: Exception) {
        }
    }

    suspend fun getCachedCategories(): List<CategoryResponse> = try {
        dao.getAllCategories().map { it.toModel() }
    } catch (_: Exception) {
        emptyList()
    }

    suspend fun cacheCategories(categories: List<CategoryResponse>) {
        try {
            val entities = categories
                .filter { it.id > 0 }
                .map { CachedCategoryEntity.fromModel(it) }
            dao.replaceCategories(entities)
        } catch (_: Exception) {
        }
    }

    suspend fun getCachedHistory(userId: Int): List<HistoryItemUiModel> {
        if (userId == -1) return emptyList()
        return try {
            dao.getHistoryForUser(userId).map { it.toUiModel() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun cacheHistory(userId: Int, items: List<HistoryItemUiModel>) {
        if (userId == -1) return
        try {
            val entities = items.map { CachedHistoryEntity.fromUiModel(userId, it) }
            dao.replaceHistoryForUser(userId, entities)
        } catch (_: Exception) {
        }
    }

    suspend fun clearAllLocalCaches() {
        try {
            dao.clearQuizzes()
            dao.clearCategories()
        } catch (_: Exception) {
        }
    }
}
