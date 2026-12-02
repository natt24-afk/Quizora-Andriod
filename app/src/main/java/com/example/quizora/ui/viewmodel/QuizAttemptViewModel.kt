package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.R
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.models.AttemptStartRequest
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.remote.parseApiError
import com.example.quizora.data.repository.PublishedQuizCache
import com.example.quizora.data.repository.QuizAttemptSession
import com.example.quizora.ui.components.subjectIconForQuiz
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class QuizAttemptUiState(
    val quizId: Int = 9,
    val title: String = "Math Basics",
    val description: String = "",
    val creatorName: String = "",
    val questionCount: Int = 10,
    val timeLimitMinutes: Int = 10,
    val iconRes: Int = R.drawable.math_icon,
    val completedAttemptId: Int? = null,
    val isLoading: Boolean = false,
    val isStarting: Boolean = false,
    val errorMessage: String? = null
)

class QuizAttemptViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)

    var uiState by mutableStateOf(QuizAttemptUiState())
        private set

    fun initialize(quizId: Int) {
        val cachedQuiz = PublishedQuizCache.quizzes?.find { it.id == quizId }
        // 1. Instant 0ms pre-population from cache or defaults
        val (defaultTitle, defaultCount, defaultTime, defaultIcon) = if (cachedQuiz != null) {
            val catName = PublishedQuizCache.categoryNames[cachedQuiz.categoryId]
            val icon = subjectIconForQuiz(cachedQuiz.title, catName, cachedQuiz.categoryId)
            val cnt = PublishedQuizCache.questionCounts[cachedQuiz.id] ?: 0
            Quadruple(cachedQuiz.title, cnt, cachedQuiz.timeLimitMinutes, icon)
        } else {
            when (quizId) {
                10 -> Quadruple("Science Quiz", 15, 15, R.drawable.science_icon)
                11 -> Quadruple("General Knowledge", 20, 15, R.drawable.general_knowledge_icon)
                else -> Quadruple("Math Basics", 10, 10, R.drawable.math_icon)
            }
        }
        val cachedDesc = cachedQuiz?.description?.trim().orEmpty()
        val cachedCreator = cachedQuiz?.let { PublishedQuizCache.creatorNames[it.creatorId] }.orEmpty()
        val userId = sessionManager.getUserId()
        val localCompletedId = if (userId != -1) {
            QuizAttemptSession.getRecentCompletedAttempts(userId)
                .firstOrNull { it.quizId == quizId }?.attemptId
                ?: PublishedQuizCache.getCompletedAttemptIds(userId)[quizId]
                ?: sessionManager.getCompletedQuizAttempts(userId)[quizId]
        } else null

        // Clean slate for the new quiz to avoid leaking questions from previous subject
        QuizAttemptSession.clearForNewQuiz(quizId, defaultTitle)

        uiState = uiState.copy(
            quizId = quizId,
            title = defaultTitle,
            description = cachedDesc,
            creatorName = cachedCreator,
            questionCount = defaultCount,
            timeLimitMinutes = defaultTime,
            iconRes = defaultIcon,
            completedAttemptId = localCompletedId,
            errorMessage = null
        )

        // 2. Fetch live quiz details, question count, categories, creator, and completed status
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val (quizResp, questionsResp, catsResp) = coroutineScope {
                    val qz = async { RetrofitClient.apiService.getQuizById(quizId) }
                    val qs = async { RetrofitClient.apiService.getQuizQuestions(quizId) }
                    val ct = async { RetrofitClient.apiService.getCategories(page = 1, size = 100) }
                    Triple(qz.await(), qs.await(), ct.await())
                }

                var serverCompletedId = localCompletedId
                if (userId != -1) {
                    try {
                        val attResp = RetrofitClient.apiService.getUserAttempts(userId = userId, page = 1, size = 100)
                        if (attResp.isSuccessful && attResp.body() != null) {
                            val serverMap = attResp.body()!!.items
                                .filter { it.status.equals("completed", ignoreCase = true) }
                                .associate { it.quizId to it.id }
                            PublishedQuizCache.updateCompletedAttempts(userId, serverMap)
                            sessionManager.saveCompletedQuizAttempts(userId, serverMap)
                            serverCompletedId = serverMap[quizId] ?: serverCompletedId
                        }
                    } catch (_: Exception) {
                    }
                }

                if (quizResp.isSuccessful && quizResp.body() != null) {
                    val quiz = quizResp.body()!!
                    val catName = if (catsResp.isSuccessful && catsResp.body() != null) {
                        catsResp.body()!!.items.find { it.id == quiz.categoryId }?.name
                    } else null
                    val icon = subjectIconForQuiz(quiz.title, catName, quiz.categoryId)
                    val realCount = if (questionsResp.isSuccessful && questionsResp.body() != null) {
                        questionsResp.body()!!.size
                    } else {
                        defaultCount
                    }
                    var creatorName = PublishedQuizCache.creatorNames[quiz.creatorId] ?: ""
                    if (creatorName.isBlank()) {
                        try {
                            val uResp = RetrofitClient.apiService.getUserById(quiz.creatorId)
                            if (uResp.isSuccessful && uResp.body() != null) {
                                creatorName = uResp.body()!!.fullName
                            }
                        } catch (_: Exception) {
                        }
                    }

                    withContext(Dispatchers.Main) {
                        QuizAttemptSession.currentQuizTitle = quiz.title
                        uiState = uiState.copy(
                            title = quiz.title,
                            description = quiz.description?.trim().orEmpty(),
                            creatorName = creatorName,
                            questionCount = realCount,
                            timeLimitMinutes = quiz.timeLimitMinutes,
                            iconRes = icon,
                            completedAttemptId = serverCompletedId
                        )
                    }
                } else if (serverCompletedId != null) {
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(completedAttemptId = serverCompletedId)
                    }
                }
            } catch (_: Exception) {
                // Keep instant defaults
            }
        }
    }

    fun startQuiz(onSuccess: (attemptId: Int) -> Unit) {
        if (uiState.completedAttemptId != null) {
            uiState = uiState.copy(errorMessage = "You have already completed this quiz. Each quiz can only be taken once.")
            return
        }
        val userId = sessionManager.getUserId().let { if (it == -1) 8 else it } // Student ID 8 (mobilestudent1)
        uiState = uiState.copy(isStarting = true, errorMessage = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val request = AttemptStartRequest(quizId = uiState.quizId, userId = userId)
                val response = RetrofitClient.apiService.startQuiz(request)
                if (response.isSuccessful && response.body() != null) {
                    val attemptBody = response.body()!!
                    QuizAttemptSession.currentAttempt = attemptBody
                    QuizAttemptSession.currentQuizId = uiState.quizId
                    QuizAttemptSession.currentQuizTitle = attemptBody.quizTitle
                    val attemptId = attemptBody.attemptId
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(isStarting = false)
                        onSuccess(attemptId)
                    }
                    return@launch
                } else if (response.code() in 400..499) {
                    val msg = parseApiError(response.errorBody(), "Unable to start this quiz.")
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(isStarting = false, errorMessage = msg)
                    }
                    return@launch
                }
            } catch (_: Exception) {
                // Network error fallback
            }

            withContext(Dispatchers.Main) {
                uiState = uiState.copy(isStarting = false)
                QuizAttemptSession.currentQuizId = uiState.quizId
                QuizAttemptSession.currentQuizTitle = uiState.title
                // Safe non-colliding attempt ID for local mode (e.g. 9010 for Science Quiz)
                val fallbackAttemptId = 9000 + uiState.quizId
                onSuccess(fallbackAttemptId)
            }
        }
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
