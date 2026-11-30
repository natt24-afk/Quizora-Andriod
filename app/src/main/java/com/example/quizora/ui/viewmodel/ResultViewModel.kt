package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.R
import com.example.quizora.data.models.AnswerResultDetail
import com.example.quizora.data.models.AttemptResultResponse
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.repository.QuizAttemptSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ResultUiState(
    val attemptId: Int = 1,
    val quizTitle: String = "Math Basics",
    val score: Int = 0,
    val maxScore: Int = 10,
    val percentage: Int = 0,
    val remark: String = "Average",
    val trophyRes: Int = R.drawable.gold_trophy_icon,
    val hasConfetti: Boolean = true,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val answerDetails: List<AnswerResultDetail> = emptyList(),
    val isLoading: Boolean = false,
    val isDetailsSheetVisible: Boolean = false,
    val errorMessage: String? = null
)

class ResultViewModel(application: Application) : AndroidViewModel(application) {

    var uiState by mutableStateOf(ResultUiState())
        private set

    fun initialize(attemptId: Int) {
        val quizTitle = QuizAttemptSession.currentQuizTitle
        val cachedAnswers = QuizAttemptSession.lastAnswerDetails
        val cachedResult = QuizAttemptSession.lastSubmittedResult

        // 1. Instant 0ms pre-population from current session (guarantees correct subject questions)
        if (cachedAnswers.isNotEmpty()) {
            val score = cachedAnswers.count { it.isCorrect }
            val maxScore = cachedAnswers.size
            val percentage = if (maxScore > 0) ((score * 100) / maxScore) else 0
            val (remark, trophy, confetti) = computeGrading(percentage)

            uiState = uiState.copy(
                attemptId = attemptId,
                quizTitle = quizTitle,
                score = score,
                maxScore = maxScore,
                percentage = percentage,
                remark = remark,
                trophyRes = trophy,
                hasConfetti = confetti,
                correctCount = score,
                wrongCount = (maxScore - score).coerceAtLeast(0),
                answerDetails = cachedAnswers,
                isLoading = false
            )
        } else if (cachedResult != null) {
            val score = cachedResult.score.toInt()
            val maxScore = if (cachedResult.maxPossibleScore > 0) cachedResult.maxPossibleScore.toInt() else 10
            val percentage = cachedResult.percentage.toInt().coerceIn(0, 100)
            val (remark, trophy, confetti) = computeGrading(percentage)

            uiState = uiState.copy(
                attemptId = attemptId,
                quizTitle = quizTitle,
                score = score,
                maxScore = maxScore,
                percentage = percentage,
                remark = remark,
                trophyRes = trophy,
                hasConfetti = confetti,
                correctCount = score,
                wrongCount = (maxScore - score).coerceAtLeast(0),
                answerDetails = cachedResult.answers,
                isLoading = false
            )
        } else {
            uiState = uiState.copy(attemptId = attemptId, quizTitle = quizTitle, isLoading = true)
        }

        // 2. Query server for attempt result if real attempt ID (< 9000)
        if (attemptId in 1..8999) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val response = RetrofitClient.apiService.getAttemptResult(attemptId)
                    if (response.isSuccessful && response.body() != null) {
                        val body = response.body()!!
                        // Cross-subject guard: only accept server result if quiz_id matches current quiz
                        if (body.quizId == QuizAttemptSession.currentQuizId && body.answers.isNotEmpty()) {
                            mapAttemptResult(body)
                        }
                    }
                } catch (_: Exception) {
                    // Retain session answers
                }
            }
        }
    }

    private suspend fun mapAttemptResult(result: AttemptResultResponse) {
        val scoreInt = result.score.toInt()
        val maxScoreInt = if (result.maxPossibleScore > 0) {
            result.maxPossibleScore.toInt()
        } else if (result.answers.isNotEmpty()) {
            result.answers.size
        } else 10

        val percentInt = result.percentage.toInt().coerceIn(0, 100)
        val (remark, trophy, confetti) = computeGrading(percentInt)

        val correct = result.answers.count { it.isCorrect }.let {
            if (it == 0 && scoreInt > 0) scoreInt else it
        }
        val wrong = (maxScoreInt - correct).coerceAtLeast(0)

        // Merge choice texts from session if available
        val mergedAnswers = result.answers.map { serverDetail ->
            val cached = QuizAttemptSession.lastAnswerDetails.firstOrNull { it.questionId == serverDetail.questionId }
            serverDetail.copy(
                chosenChoiceText = serverDetail.chosenChoiceText ?: cached?.chosenChoiceText,
                correctChoiceText = serverDetail.correctChoiceText ?: cached?.correctChoiceText
            )
        }

        withContext(Dispatchers.Main) {
            uiState = uiState.copy(
                score = scoreInt,
                maxScore = maxScoreInt,
                percentage = percentInt,
                remark = remark,
                trophyRes = trophy,
                hasConfetti = confetti,
                correctCount = correct,
                wrongCount = wrong,
                answerDetails = mergedAnswers,
                isLoading = false
            )
        }
    }

    /**
     * Exact grading tiering requested:
     * • 96% – 100% : Excellinte ka! (Diamond trophy + Confetti)
     * • 90% – 95%  : Very Good      (Gold trophy + Confetti)
     * • 84% – 89%  : Good           (Gold trophy + Confetti)
     * • 78% – 83%  : Average        (Gold trophy + Confetti)
     * • 75% – 77%  : Passed         (Silver trophy - No confetti)
     * • Below 75%  : Failed         (Bronze trophy - No confetti)
     */
    private fun computeGrading(percentage: Int): Triple<String, Int, Boolean> {
        return when {
            percentage in 96..100 -> Triple("Excellinte ka!", R.drawable.diamond_trophy_icon, true)
            percentage in 90..95 -> Triple("Very Good", R.drawable.gold_trophy_icon, true)
            percentage in 84..89 -> Triple("Good", R.drawable.gold_trophy_icon, true)
            percentage in 78..83 -> Triple("Average", R.drawable.gold_trophy_icon, true)
            percentage in 75..77 -> Triple("Passed", R.drawable.silver_trophy_icon, false)
            else -> Triple("Failed", R.drawable.bronze_trophy_icon, false)
        }
    }

    fun showDetailsSheet(show: Boolean) {
        uiState = uiState.copy(isDetailsSheetVisible = show)
    }
}
