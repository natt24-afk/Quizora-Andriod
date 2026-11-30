package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.models.AttemptSummaryResponse
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.repository.QuizAttemptSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(HistoryUiState())
        private set

    init {
        loadHistory()
    }

    fun loadHistory() {
        val userId = sessionManager.getUserId()

        // If not logged in, show empty history
        if (userId == -1) {
            uiState = uiState.copy(historyItems = emptyList(), isLoading = false)
            return
        }

        // 1. Immediately display any local session completed attempts for THIS user (0ms UI latency)
        val localItems = QuizAttemptSession.getRecentCompletedAttempts(userId).map { record ->
            HistoryItemUiModel(
                attemptId = record.attemptId,
                quizId = record.quizId,
                quizTitle = record.quizTitle,
                scoreText = record.formattedScore,
                dateText = record.formattedDate,
                isPassed = record.isPassed
            )
        }
        if (localItems.isNotEmpty() && uiState.historyItems.isEmpty()) {
            uiState = uiState.copy(historyItems = localItems, isLoading = false)
        }

        // 2. Fetch server history for this specific student
        viewModelScope.launch(Dispatchers.IO) {
            var serverItems: List<AttemptSummaryResponse> = emptyList()
            try {
                val response = withTimeoutOrNull(3000L) {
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

            val mappedServerItems = serverItems.map { it.toUiModel() }

            // Combine session completed attempts with server items, strictly for this user
            val combined = mutableListOf<HistoryItemUiModel>()
            combined.addAll(localItems)
            for (sItem in mappedServerItems) {
                if (combined.none { it.attemptId == sItem.attemptId }) {
                    combined.add(sItem)
                }
            }

            withContext(Dispatchers.Main) {
                if (uiState.historyItems != combined || uiState.isLoading) {
                    uiState = uiState.copy(
                        historyItems = combined,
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

        val formattedDate = formatDate(completedAt ?: startedAt)

        return HistoryItemUiModel(
            attemptId = id,
            quizId = quizId,
            quizTitle = title,
            scoreText = formattedScore,
            dateText = formattedDate,
            isPassed = isPassed
        )
    }

    private fun formatDate(rawDate: String?): String {
        if (rawDate.isNullOrBlank()) return "Recent"
        return try {
            val cleanDate = rawDate.replace("T", " ")
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = inputFormat.parse(cleanDate.substring(0, 10)) ?: Date()
            val outputFormat = SimpleDateFormat("MMM d, yyyy", Locale.US)
            outputFormat.format(date)
        } catch (_: Exception) {
            "Recent"
        }
    }
}
