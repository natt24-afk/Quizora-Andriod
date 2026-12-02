package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.QuizoraApplication
import com.example.quizora.data.models.AttemptSummaryResponse
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.repository.PublishedQuizCache
import com.example.quizora.data.repository.QuizAttemptSession
import com.example.quizora.ui.components.formatIsoDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

data class HistoryItemUiModel(
    val attemptId: Int,
    val quizId: Int,
    val quizTitle: String,
    val scoreText: String, // e.g. "80% • 8/10"
    val dateText: String,  // e.g. "Apr 25, 2025"
    val isPassed: Boolean
)

data class HistoryUiState(
    val historyItems: List<HistoryItemUiModel> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val appContainer = (application as QuizoraApplication).appContainer
    private val sessionManager = appContainer.sessionManager
    private val repository = appContainer.quizoraRepository

    var uiState by mutableStateOf(buildInitialState())
        private set

    init {
        loadHistory()
    }

    private fun localHistoryItems(userId: Int): List<HistoryItemUiModel> {
        if (userId == -1) return emptyList()
        return QuizAttemptSession.getRecentCompletedAttempts(userId).map { record ->
            HistoryItemUiModel(
                attemptId = record.attemptId,
                quizId = record.quizId,
                quizTitle = record.quizTitle,
                scoreText = record.formattedScore,
                dateText = record.formattedDate,
                isPassed = record.isPassed
            )
        }
    }

    private fun mergeHistory(
        primary: List<HistoryItemUiModel>,
        secondary: List<HistoryItemUiModel>
    ): List<HistoryItemUiModel> {
        if (secondary.isEmpty()) return primary
        if (primary.isEmpty()) return secondary
        val seenIds = primary.mapTo(HashSet()) { it.attemptId }
        val combined = ArrayList<HistoryItemUiModel>(primary.size + secondary.size)
        combined.addAll(primary)
        for (item in secondary) {
            if (seenIds.add(item.attemptId)) {
                combined.add(item)
            }
        }
        return combined
    }

    private fun buildInitialState(): HistoryUiState {
        val userId = sessionManager.getUserId()
        if (userId == -1) {
            return HistoryUiState(historyItems = emptyList(), isLoading = false)
        }
        val instantItems = mergeHistory(localHistoryItems(userId), PublishedQuizCache.getHistoryItems(userId))
        val hasKnownHistory = instantItems.isNotEmpty() || PublishedQuizCache.hasHistoryCacheFor(userId)
        return HistoryUiState(
            historyItems = instantItems,
            // Show spinner instead of flashing "No Quiz History Yet" before first fetch finishes
            isLoading = !hasKnownHistory
        )
    }

    fun loadHistory() {
        val userId = sessionManager.getUserId()

        // If not logged in, show empty history
        if (userId == -1) {
            uiState = uiState.copy(historyItems = emptyList(), isLoading = false)
            return
        }

        // 1. Immediately display local session + cached history for THIS user (0ms latency)
        val localItems = localHistoryItems(userId)
        val cachedOrLocal = mergeHistory(localItems, PublishedQuizCache.getHistoryItems(userId))
        val shouldShowLoading = cachedOrLocal.isEmpty() && !PublishedQuizCache.hasHistoryCacheFor(userId)
        if (uiState.historyItems != cachedOrLocal || uiState.isLoading != shouldShowLoading) {
            uiState = uiState.copy(
                historyItems = cachedOrLocal,
                isLoading = shouldShowLoading
            )
        }

        // 2. Fetch server history for this specific student
        viewModelScope.launch(Dispatchers.IO) {
            var serverItems: List<AttemptSummaryResponse>? = null
            try {
                val response = withTimeoutOrNull(4000L) {
                    RetrofitClient.apiService.getUserAttempts(userId = userId, page = 1, size = 50)
                }
                if (response?.isSuccessful == true && response.body() != null) {
                    serverItems = response.body()!!.items.filter {
                        it.status.equals("completed", ignoreCase = true)
                    }
                }
            } catch (_: Exception) {
                // Network error fallback
            }

            val finalItems = if (serverItems != null) {
                val merged = mergeHistory(localItems, serverItems.map { it.toUiModel() })
                PublishedQuizCache.updateHistoryItems(userId, merged)
                repository.cacheHistory(userId, merged)
                merged
            } else {
                val roomHistory = repository.getCachedHistory(userId)
                mergeHistory(cachedOrLocal, roomHistory)
            }

            withContext(Dispatchers.Main) {
                if (uiState.historyItems != finalItems || uiState.isLoading) {
                    uiState = uiState.copy(
                        historyItems = finalItems,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun AttemptSummaryResponse.toUiModel(): HistoryItemUiModel {
        val title = quizTitle ?: when (quizId) {
            10 -> "Science Quiz"
            11 -> "General Knowledge"
            else -> "Math Basics"
        }

        val roundedPercent = percentage.toInt()
        val scoreInt = score.toInt()
        val maxScoreInt = if (maxPossibleScore > 0) maxPossibleScore.toInt() else 10
        val formattedScore = "$roundedPercent% • $scoreInt/$maxScoreInt"

        val formattedDate = formatIsoDate(completedAt ?: startedAt)

        return HistoryItemUiModel(
            attemptId = id,
            quizId = quizId,
            quizTitle = title,
            scoreText = formattedScore,
            dateText = formattedDate,
            isPassed = isPassed
        )
    }
}
