package com.example.quizora.data.repository

import com.example.quizora.data.models.AnswerResultDetail
import com.example.quizora.data.models.AttemptResultResponse
import com.example.quizora.data.models.AttemptStartResponse
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CompletedQuizRecord(
    val userId: Int,
    val attemptId: Int,
    val quizId: Int,
    val quizTitle: String,
    val score: Float,
    val maxScore: Float,
    val percentage: Float,
    val isPassed: Boolean,
    val timestamp: Long = System.currentTimeMillis()
) {
    val formattedScore: String
        get() = "${percentage.toInt()}% • ${score.toInt()}/${if (maxScore > 0) maxScore.toInt() else 10}"

    val formattedDate: String
        get() = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(timestamp))
}

object QuizAttemptSession {
    var currentAttempt: AttemptStartResponse? = null
    var currentQuizId: Int = 9
    var currentQuizTitle: String = "Math Basics"
    var lastSubmittedResult: AttemptResultResponse? = null
    var lastAnswerDetails: List<AnswerResultDetail> = emptyList()

    // Session cache of all completed attempts, strictly isolated per user
    val recentCompletedAttempts = mutableListOf<CompletedQuizRecord>()

    fun clearForNewQuiz(quizId: Int, quizTitle: String) {
        currentAttempt = null
        currentQuizId = quizId
        currentQuizTitle = quizTitle
        lastSubmittedResult = null
        lastAnswerDetails = emptyList()
    }

    /**
     * Completely wipes all in-memory cache when logging out or switching accounts.
     */
    fun clearAll() {
        currentAttempt = null
        currentQuizId = 9
        currentQuizTitle = "Math Basics"
        lastSubmittedResult = null
        lastAnswerDetails = emptyList()
        recentCompletedAttempts.clear()
    }

    fun getRecentCompletedAttempts(userId: Int): List<CompletedQuizRecord> {
        if (userId == -1) return emptyList()
        return recentCompletedAttempts.filter { it.userId == userId }
    }

    fun recordCompletedAttempt(
        userId: Int,
        attemptId: Int,
        quizId: Int,
        quizTitle: String,
        score: Float,
        maxScore: Float,
        percentage: Float,
        isPassed: Boolean
    ) {
        if (userId == -1) return

        val record = CompletedQuizRecord(
            userId = userId,
            attemptId = attemptId,
            quizId = quizId,
            quizTitle = quizTitle,
            score = score,
            maxScore = maxScore,
            percentage = percentage,
            isPassed = isPassed
        )

        // Prepend so the latest attempt is always first
        recentCompletedAttempts.removeAll { it.userId == userId && it.attemptId == attemptId }
        recentCompletedAttempts.add(0, record)
    }
}
