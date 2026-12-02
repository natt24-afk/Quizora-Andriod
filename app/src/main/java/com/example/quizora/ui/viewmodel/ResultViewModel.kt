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
import com.example.quizora.data.repository.PublishedQuizCache
import com.example.quizora.data.repository.QuizAttemptSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

data class ResultUiState(
    val attemptId: Int = 1,
    val quizTitle: String = "Quiz Result",
    val score: Int = 0,
    val maxScore: Int = 10,
    val percentage: Int = 0,
    val remark: String = "Average",
    val trophyRes: Int = R.drawable.gold_trophy_icon,
    val hasConfetti: Boolean = true,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val answerDetails: List<AnswerResultDetail> = emptyList(),
    val isTimedOutSubmission: Boolean = false,
    val isLoading: Boolean = false,
    val isDetailsSheetVisible: Boolean = false,
    val errorMessage: String? = null
)

class ResultViewModel(application: Application) : AndroidViewModel(application) {

    var uiState by mutableStateOf(ResultUiState())
        private set

    fun initialize(attemptId: Int) {
        val cachedResult = QuizAttemptSession.lastSubmittedResult
        val cachedAnswers = QuizAttemptSession.lastAnswerDetails
        val isJustSubmitted = cachedResult?.id == attemptId
        val timedOutNow = isJustSubmitted && QuizAttemptSession.lastAttemptTimedOut

        // 1. Instant 0ms pre-population ONLY when attemptId matches the cached attempt
        if (isJustSubmitted && cachedAnswers.isNotEmpty()) {
            val score = cachedAnswers.count { it.isCorrect }
            val maxScore = cachedAnswers.size
            val percentage = if (maxScore > 0) ((score * 100f) / maxScore).roundToInt() else 0
            val (remark, trophy, confetti) = computeGrading(percentage)

            uiState = ResultUiState(
                attemptId = attemptId,
                quizTitle = QuizAttemptSession.currentQuizTitle,
                score = score,
                maxScore = maxScore,
                percentage = percentage,
                remark = remark,
                trophyRes = trophy,
                hasConfetti = confetti,
                correctCount = score,
                wrongCount = (maxScore - score).coerceAtLeast(0),
                answerDetails = cachedAnswers,
                isTimedOutSubmission = timedOutNow,
                isLoading = false
            )
        } else if (isJustSubmitted) {
            val score = cachedResult.score.roundToInt()
            val maxScore = if (cachedResult.maxPossibleScore > 0) cachedResult.maxPossibleScore.roundToInt() else 10
            val percentage = cachedResult.percentage.roundToInt().coerceIn(0, 100)
            val (remark, trophy, confetti) = computeGrading(percentage)

            uiState = ResultUiState(
                attemptId = attemptId,
                quizTitle = QuizAttemptSession.currentQuizTitle,
                score = score,
                maxScore = maxScore,
                percentage = percentage,
                remark = remark,
                trophyRes = trophy,
                hasConfetti = confetti,
                correctCount = score,
                wrongCount = (maxScore - score).coerceAtLeast(0),
                answerDetails = cachedResult.answers,
                isTimedOutSubmission = timedOutNow,
                isLoading = false
            )
        } else {
            val sessionRecord = QuizAttemptSession.recentCompletedAttempts.firstOrNull {
                it.attemptId == attemptId
            }
            if (sessionRecord != null) {
                val score = sessionRecord.score.roundToInt()
                val maxScore = if (sessionRecord.maxScore > 0f) sessionRecord.maxScore.roundToInt() else 10
                val percentage = sessionRecord.percentage.roundToInt().coerceIn(0, 100)
                val (remark, trophy, confetti) = computeGrading(percentage)
                uiState = ResultUiState(
                    attemptId = attemptId,
                    quizTitle = sessionRecord.quizTitle,
                    score = score,
                    maxScore = maxScore,
                    percentage = percentage,
                    remark = remark,
                    trophyRes = trophy,
                    hasConfetti = confetti,
                    correctCount = score,
                    wrongCount = (maxScore - score).coerceAtLeast(0),
                    answerDetails = emptyList(),
                    isLoading = false
                )
            } else {
                uiState = ResultUiState(
                    attemptId = attemptId,
                    quizTitle = "Quiz Result",
                    isLoading = attemptId in 1..8999
                )
            }
        }

        // 2. Always fetch authoritative attempt result from backend for real attempt IDs
        if (attemptId in 1..8999) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val response = RetrofitClient.apiService.getAttemptResult(attemptId)
                    if (response.isSuccessful && response.body() != null) {
                        val body = response.body()!!

                        val cachedTitle = PublishedQuizCache.quizzes?.find { it.id == body.quizId }?.title
                        val (quizResp, questionsResp) = coroutineScope {
                            val qz = async {
                                if (cachedTitle == null) {
                                    try { RetrofitClient.apiService.getQuizById(body.quizId) } catch (_: Exception) { null }
                                } else null
                            }
                            val qs = async {
                                try { RetrofitClient.apiService.getQuizQuestions(body.quizId) } catch (_: Exception) { null }
                            }
                            qz.await() to qs.await()
                        }

                        val resolvedTitle = cachedTitle
                            ?: quizResp?.takeIf { it.isSuccessful }?.body()?.title
                            ?: uiState.quizTitle

                        val choiceTextById = if (questionsResp?.isSuccessful == true && questionsResp.body() != null) {
                            questionsResp.body()!!
                                .flatMap { it.choices }
                                .associate { it.id to it.choiceText }
                        } else {
                            emptyMap()
                        }

                        mapAttemptResult(
                            result = body,
                            quizTitle = resolvedTitle,
                            choiceTextById = choiceTextById,
                            fallbackAnswers = if (isJustSubmitted) cachedAnswers else emptyList()
                        )
                    } else {
                        withContext(Dispatchers.Main) {
                            uiState = uiState.copy(isLoading = false)
                        }
                    }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(isLoading = false)
                    }
                }
            }
        }
    }

    private suspend fun mapAttemptResult(
        result: AttemptResultResponse,
        quizTitle: String,
        choiceTextById: Map<Int, String>,
        fallbackAnswers: List<AnswerResultDetail>
    ) {
        val answersSource = result.answers.ifEmpty { fallbackAnswers }

        val scoreInt = result.score.roundToInt()
        val maxScoreInt = when {
            result.maxPossibleScore > 0f -> result.maxPossibleScore.roundToInt()
            answersSource.isNotEmpty() -> answersSource.size
            else -> 10
        }

        val percentInt = result.percentage.roundToInt().coerceIn(0, 100)
        val (remark, trophy, confetti) = computeGrading(percentInt)

        val totalQuestions = answersSource.size
        val correct = if (totalQuestions > 0) {
            answersSource.count { it.isCorrect }
        } else {
            scoreInt
        }
        val wrong = if (totalQuestions > 0) {
            (totalQuestions - correct).coerceAtLeast(0)
        } else {
            (maxScoreInt - correct).coerceAtLeast(0)
        }

        val enrichedAnswers = answersSource.map { detail ->
            val cached = fallbackAnswers.firstOrNull { it.questionId == detail.questionId }
            detail.copy(
                chosenChoiceText = detail.chosenChoiceText
                    ?: detail.chosenChoiceId?.let { choiceTextById[it] }
                    ?: cached?.chosenChoiceText,
                correctChoiceText = detail.correctChoiceText
                    ?: detail.correctChoiceId?.let { choiceTextById[it] }
                    ?: cached?.correctChoiceText
            )
        }

        withContext(Dispatchers.Main) {
            uiState = uiState.copy(
                quizTitle = quizTitle,
                score = scoreInt,
                maxScore = maxScoreInt,
                percentage = percentInt,
                remark = remark,
                trophyRes = trophy,
                hasConfetti = confetti,
                correctCount = correct,
                wrongCount = wrong,
                answerDetails = enrichedAnswers,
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
