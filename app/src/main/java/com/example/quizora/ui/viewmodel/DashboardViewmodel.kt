package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.repository.QuizAttemptSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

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

data class DashboardUiState(
    val studentName: String = "Student",
    val totalQuizzesTaken: Int = 0,
    val averageScorePercent: Int = 0,
    val streakCount: Int = 0,
    val availableQuizzes: List<QuizResponse> = defaultQuizzes,
    val isLoading: Boolean = false
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(DashboardUiState())
        private set

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        val name = sessionManager.getFullName() ?: sessionManager.getUsername() ?: "Student"
        val userId = sessionManager.getUserId()

        // If not logged in, show a clean slate
        if (userId == -1) {
            uiState = uiState.copy(
                studentName = name,
                totalQuizzesTaken = 0,
                averageScorePercent = 0,
                streakCount = 0,
                isLoading = false
            )
            return
        }

        // 1. Immediately compute initial stats from THIS user's session cache and streak (0ms latency)
        val sessionRecords = QuizAttemptSession.getRecentCompletedAttempts(userId)
        val localStreak = sessionManager.getStreakCount(userId)

        if (sessionRecords.isNotEmpty()) {
            val localTotal = sessionRecords.size
            val localAvg = (sessionRecords.sumOf { it.percentage.toDouble() } / localTotal).roundToInt()
            uiState = uiState.copy(
                studentName = name,
                totalQuizzesTaken = localTotal,
                averageScorePercent = localAvg,
                streakCount = localStreak.coerceAtLeast(1)
            )
        } else {
            // New accounts with 0 attempts start at 0 quizzes, 0% avg, 0 streak
            uiState = uiState.copy(
                studentName = name,
                totalQuizzesTaken = 0,
                averageScorePercent = 0,
                streakCount = localStreak
            )
        }

        // 2. Fetch live data from backend for this specific student
        viewModelScope.launch(Dispatchers.IO) {
            var quizzes = defaultQuizzes
            var totalAttempts = 0
            var avgPercent = 0
            var finalStreak = localStreak

            try {
                // Fetch quizzes
                val quizResponse = RetrofitClient.apiService.getQuizzes(page = 1, size = 10)
                if (quizResponse.isSuccessful && quizResponse.body() != null) {
                    quizzes = quizResponse.body()!!.items
                }

                // Fetch attempt history strictly for this userId
                val attemptResponse = RetrofitClient.apiService.getUserAttempts(userId)
                if (attemptResponse.isSuccessful && attemptResponse.body() != null) {
                    val serverAttempts = attemptResponse.body()!!.items.filter {
                        it.status.equals("completed", ignoreCase = true)
                    }

                    // Collect all unique completed percentages and dates for THIS user
                    val allPercentages = mutableListOf<Double>()
                    val allDates = mutableListOf<Date>()

                    for (sa in serverAttempts) {
                        allPercentages.add(sa.percentage.toDouble())
                        val d = parseAttemptDate(sa.completedAt ?: sa.startedAt)
                        if (d != null) allDates.add(d)
                    }

                    // Also incorporate any fresh attempts in current session for THIS user
                    for (rec in sessionRecords) {
                        if (serverAttempts.none { it.id == rec.attemptId }) {
                            allPercentages.add(rec.percentage.toDouble())
                            allDates.add(Date(rec.timestamp))
                        }
                    }

                    // 1. Trophy Quizzes: Total quizzes completed by this student
                    totalAttempts = allPercentages.size

                    // 2. Star Rating: Average score percentage across all quizzes completed by this student
                    if (totalAttempts > 0) {
                        avgPercent = (allPercentages.sum() / totalAttempts).roundToInt()
                    } else {
                        avgPercent = 0
                    }

                    // 3. Fire Streak: Increments by 1 for each day student takes a quiz
                    finalStreak = computeDailyStreak(allDates, localStreak)
                }
            } catch (_: Exception) {
                // Fallback to session values if offline
                if (sessionRecords.isNotEmpty()) {
                    totalAttempts = sessionRecords.size
                    avgPercent = (sessionRecords.sumOf { it.percentage.toDouble() } / totalAttempts).roundToInt()
                    finalStreak = localStreak.coerceAtLeast(1)
                }
            }

            withContext(Dispatchers.Main) {
                uiState = uiState.copy(
                    totalQuizzesTaken = totalAttempts,
                    averageScorePercent = avgPercent,
                    streakCount = finalStreak,
                    availableQuizzes = quizzes,
                    isLoading = false
                )
            }
        }
    }

    /**
     * Computes the daily streak from a list of quiz completion dates.
     * Consecutive days of quiz-taking increment the streak.
     */
    private fun computeDailyStreak(dates: List<Date>, localStreak: Int): Int {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val uniqueDays = dates.map { sdf.format(it) }.distinct().sortedDescending()
        if (uniqueDays.isEmpty()) return localStreak.coerceAtLeast(0)

        val todayStr = sdf.format(Date())
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStr = sdf.format(cal.time)

        val mostRecentDay = uniqueDays.first()
        // If the latest quiz wasn't taken today or yesterday, the streak is broken
        if (mostRecentDay != todayStr && mostRecentDay != yesterdayStr) {
            return 0
        }

        var streak = 0
        val checkCal = Calendar.getInstance()
        if (mostRecentDay == yesterdayStr) {
            checkCal.add(Calendar.DAY_OF_YEAR, -1)
        }

        for (day in uniqueDays) {
            val expectedStr = sdf.format(checkCal.time)
            if (day == expectedStr) {
                streak++
                checkCal.add(Calendar.DAY_OF_YEAR, -1)
            } else if (day < expectedStr) {
                break
            }
        }

        return maxOf(streak, localStreak)
    }

    private fun parseAttemptDate(raw: String?): Date? {
        if (raw.isNullOrBlank()) return null
        return try {
            val clean = raw.replace("T", " ")
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            sdf.parse(clean.substring(0, 10))
        } catch (_: Exception) {
            null
        }
    }
}
