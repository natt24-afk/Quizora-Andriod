package com.example.quizora.data.repository

import com.example.quizora.data.models.CategoryResponse
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.ui.viewmodel.HistoryItemUiModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/**
 * In-memory cache of the latest live published quizzes, categories, and question counts
 * fetched from the backend. Avoids flashing hardcoded fallback quizzes while ensuring
 * drafted or deleted quizzes never briefly reappear during tab navigation.
 */
object PublishedQuizCache {
    @Volatile
    var quizzes: List<QuizResponse>? = null

    @Volatile
    var categories: List<CategoryResponse>? = null

    @Volatile
    var categoryNames: Map<Int, String> = emptyMap()

    @Volatile
    var questionCounts: Map<Int, Int> = emptyMap()

    @Volatile
    private var questionCountsFetchedAtMs: Long = 0L

    private const val QUESTION_COUNT_CACHE_TTL_MS = 30_000L

    @Volatile
    var creatorNames: Map<Int, String> = emptyMap()

    @Volatile
    private var completedOwnerUserId: Int = -1

    @Volatile
    private var completedAttemptIdsByQuiz: Map<Int, Int>? = null

    @Volatile
    private var historyOwnerUserId: Int = -1

    @Volatile
    private var cachedHistoryItems: List<HistoryItemUiModel>? = null

    fun getHistoryItems(userId: Int): List<HistoryItemUiModel> {
        if (userId == -1 || historyOwnerUserId != userId) return emptyList()
        return cachedHistoryItems ?: emptyList()
    }

    fun hasHistoryCacheFor(userId: Int): Boolean {
        return userId != -1 && historyOwnerUserId == userId && cachedHistoryItems != null
    }

    fun updateHistoryItems(userId: Int, items: List<HistoryItemUiModel>) {
        if (userId == -1) return
        historyOwnerUserId = userId
        cachedHistoryItems = items
    }

    fun getCompletedAttemptIds(userId: Int): Map<Int, Int> {
        if (userId == -1 || completedOwnerUserId != userId) return emptyMap()
        return completedAttemptIdsByQuiz ?: emptyMap()
    }

    fun hasCompletedCacheFor(userId: Int): Boolean {
        return userId != -1 && completedOwnerUserId == userId && completedAttemptIdsByQuiz != null
    }

    fun updateCompletedAttempts(userId: Int, completedMap: Map<Int, Int>) {
        if (userId == -1) return
        completedOwnerUserId = userId
        completedAttemptIdsByQuiz = completedMap
    }

    fun recordCompletedAttempt(userId: Int, quizId: Int, attemptId: Int) {
        if (userId == -1) return
        val base = if (completedOwnerUserId == userId) {
            completedAttemptIdsByQuiz ?: emptyMap()
        } else {
            emptyMap()
        }
        completedOwnerUserId = userId
        completedAttemptIdsByQuiz = base + (quizId to attemptId)
    }

    fun resolveCompletedAttempts(userId: Int, persistedMap: Map<Int, Int>): Map<Int, Int> {
        if (userId == -1) return emptyMap()
        val sessionMap = QuizAttemptSession.getRecentCompletedAttempts(userId)
            .associate { it.quizId to it.attemptId }
        return persistedMap + getCompletedAttemptIds(userId) + sessionMap
    }

    suspend fun fetchQuestionCounts(
        quizzes: List<QuizResponse>,
        fallbackCounts: Map<Int, Int> = emptyMap(),
        forceRefresh: Boolean = false
    ): Map<Int, Int> {
        if (quizzes.isEmpty()) return emptyMap()
        val now = System.currentTimeMillis()
        val isCacheFresh = !forceRefresh && (now - questionCountsFetchedAtMs) < QUESTION_COUNT_CACHE_TTL_MS
        val known = fallbackCounts + questionCounts
        val toFetch = if (isCacheFresh) {
            quizzes.filter { !known.containsKey(it.id) }
        } else {
            quizzes
        }
        if (toFetch.isEmpty()) {
            return quizzes.associate { it.id to (known[it.id] ?: 0) }
        }

        val fetched = coroutineScope {
            toFetch.map { q ->
                async {
                    val r = try { RetrofitClient.apiService.getQuizQuestions(q.id) } catch (_: Exception) { null }
                    val count = if (r?.isSuccessful == true) r.body()?.size ?: 0 else (known[q.id] ?: 0)
                    q.id to count
                }
            }.awaitAll().toMap()
        }
        questionCounts = known + fetched
        questionCountsFetchedAtMs = System.currentTimeMillis()
        return quizzes.associate { it.id to (questionCounts[it.id] ?: 0) }
    }

    fun update(
        quizzes: List<QuizResponse>,
        categories: List<CategoryResponse>? = null,
        categoryNames: Map<Int, String>? = null,
        questionCounts: Map<Int, Int>? = null,
        creatorNames: Map<Int, String>? = null
    ) {
        this.quizzes = quizzes
        if (categories != null) this.categories = categories
        if (categoryNames != null) this.categoryNames = categoryNames
        if (questionCounts != null) {
            this.questionCounts = this.questionCounts + questionCounts
            this.questionCountsFetchedAtMs = System.currentTimeMillis()
        }
        if (creatorNames != null) this.creatorNames = this.creatorNames + creatorNames
    }

    fun clear() {
        quizzes = null
        categories = null
        categoryNames = emptyMap()
        questionCounts = emptyMap()
        questionCountsFetchedAtMs = 0L
        creatorNames = emptyMap()
        completedOwnerUserId = -1
        completedAttemptIdsByQuiz = null
        historyOwnerUserId = -1
        cachedHistoryItems = null
    }
}
