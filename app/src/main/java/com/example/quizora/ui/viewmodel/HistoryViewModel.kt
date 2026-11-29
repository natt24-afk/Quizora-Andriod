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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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
    val isLoading: Boolean = true,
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
        uiState = uiState.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            val startTime = System.currentTimeMillis()
            var mappedItems: List<HistoryItemUiModel> = emptyList()

            try {
                if (userId != -1) {
                    // Maximum 1-second timeout on network so it never hangs or lags
                    val response = withTimeoutOrNull(1000L) {
                        RetrofitClient.apiService.getUserAttempts(userId = userId, page = 1, size = 50)
                    }
                    if (response?.isSuccessful == true && response.body() != null) {
                        val serverItems = response.body()!!.items
                        if (serverItems.isNotEmpty()) {
                            mappedItems = serverItems.map { it.toUiModel() }
                        }
                    }
                }
            } catch (_: Exception) {
                mappedItems = emptyList()
            }

            // Exactly 1 second smooth loading delay as requested
            val elapsedTime = System.currentTimeMillis() - startTime
            val remainingDelay = (1000L - elapsedTime).coerceAtLeast(0L)
            if (remainingDelay > 0) {
                delay(remainingDelay)
            }

            withContext(Dispatchers.Main) {
                uiState = uiState.copy(
                    historyItems = mappedItems,
                    isLoading = false
                )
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
