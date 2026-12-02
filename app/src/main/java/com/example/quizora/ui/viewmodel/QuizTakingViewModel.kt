package com.example.quizora.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.models.AnswerResultDetail
import com.example.quizora.data.models.AnswerSubmissionItem
import com.example.quizora.data.models.AttemptResultResponse
import com.example.quizora.data.models.ChoiceStudentView
import com.example.quizora.data.models.QuestionStudentView
import com.example.quizora.data.models.QuizSubmissionRequest
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.repository.PublishedQuizCache
import com.example.quizora.data.repository.QuizAttemptSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class QuizTakingUiState(
    val attemptId: Int = 1,
    val quizTitle: String = "Math Basics",
    val questions: List<QuestionStudentView> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(), // questionId -> chosenChoiceId
    val isSubmitting: Boolean = false,
    val isTimedOut: Boolean = false,
    val autoSubmittedAttemptId: Int? = null,
    val errorMessage: String? = null
) {
    val currentQuestion: QuestionStudentView?
        get() = questions.getOrNull(currentIndex)

    val isLastQuestion: Boolean
        get() = questions.isNotEmpty() && currentIndex == questions.size - 1

    val answeredCount: Int
        get() = selectedAnswers.size

    val questionCounterText: String
        get() = if (questions.isEmpty()) "1 / 1" else "${currentIndex + 1} / ${questions.size}"
}

class QuizTakingViewModel(application: Application) : AndroidViewModel(application) {

    var uiState by mutableStateOf(QuizTakingUiState())
        private set

    // Isolated timer state so 1-second countdown ticks only recompose the timer label, not the entire screen
    var remainingSeconds by mutableIntStateOf(600)
        private set

    private var timerJob: Job? = null

    fun initialize(attemptId: Int) {
        val session = QuizAttemptSession.currentAttempt
        val quizId = QuizAttemptSession.currentQuizId
        val quizTitle = session?.quizTitle ?: QuizAttemptSession.currentQuizTitle

        // Subject isolation: only use live session if it matches the current quizId
        val (loadedQuestions, totalMinutes) = when {
            session != null && session.quizId == quizId && session.questions.isNotEmpty() -> {
                Pair(session.questions, session.timeLimitMinutes)
            }
            quizId == 10 || quizTitle.contains("Science", ignoreCase = true) -> {
                Pair(getScienceQuestions(), 15)
            }
            quizId == 11 || quizTitle.contains("General", ignoreCase = true) -> {
                Pair(getGeneralKnowledgeQuestions(), 15)
            }
            else -> {
                Pair(getMathQuestions(), 10)
            }
        }

        val totalSeconds = totalMinutes * 60
        remainingSeconds = totalSeconds

        uiState = uiState.copy(
            attemptId = attemptId,
            quizTitle = quizTitle,
            questions = loadedQuestions,
            currentIndex = 0,
            selectedAnswers = emptyMap(),
            isSubmitting = false,
            isTimedOut = false,
            autoSubmittedAttemptId = null
        )

        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (remainingSeconds > 0 && !uiState.isSubmitting && !uiState.isTimedOut) {
                delay(1000L)
                val updated = (remainingSeconds - 1).coerceAtLeast(0)
                remainingSeconds = updated
                if (updated <= 0) {
                    // Time limit reached: show message & auto-record answered questions (e.g. 7/10)
                    uiState = uiState.copy(isTimedOut = true)
                    submitQuiz(isAutoTimeout = true) { submittedId ->
                        uiState = uiState.copy(autoSubmittedAttemptId = submittedId)
                    }
                    break
                }
            }
        }
    }

    fun selectChoice(questionId: Int, choiceId: Int) {
        if (uiState.isTimedOut || uiState.isSubmitting) return
        val updatedMap = uiState.selectedAnswers.toMutableMap()
        updatedMap[questionId] = choiceId
        uiState = uiState.copy(selectedAnswers = updatedMap)
    }

    fun onNextOrSubmit(onSubmitted: (attemptId: Int) -> Unit) {
        if (uiState.isTimedOut || uiState.isSubmitting) return
        if (!uiState.isLastQuestion) {
            uiState = uiState.copy(currentIndex = uiState.currentIndex + 1)
        } else {
            submitQuiz(isAutoTimeout = false, onSubmitted = onSubmitted)
        }
    }

    fun submitQuiz(
        isAutoTimeout: Boolean = false,
        onSubmitted: (attemptId: Int) -> Unit
    ) {
        if (uiState.isSubmitting) return
        timerJob?.cancel()
        QuizAttemptSession.lastAttemptTimedOut = isAutoTimeout
        uiState = uiState.copy(isSubmitting = true, isTimedOut = isAutoTimeout)

        // 1. Evaluate answers locally immediately so question details and scores are 100% accurate
        val localDetails = uiState.questions.map { q ->
            val chosenId = uiState.selectedAnswers[q.id]
            val correctId = getCorrectChoiceId(q.id)
            val isCorrect = (chosenId != null && chosenId == correctId)
            val chosenText = q.choices.firstOrNull { it.id == chosenId }?.choiceText
            val correctText = q.choices.firstOrNull { it.id == correctId }?.choiceText

            AnswerResultDetail(
                questionId = q.id,
                questionText = q.questionText,
                chosenChoiceId = chosenId,
                correctChoiceId = correctId,
                isCorrect = isCorrect,
                pointsAwarded = if (isCorrect) 1.0f else 0.0f,
                maxPoints = 1.0f,
                chosenChoiceText = chosenText,
                correctChoiceText = correctText
            )
        }

        val totalScore = localDetails.count { it.isCorrect }.toFloat()
        val maxScore = localDetails.size.toFloat()
        val percentage = if (maxScore > 0) (totalScore / maxScore) * 100f else 0f

        val sessionManager = SessionManager(getApplication())
        val currentUserId = sessionManager.getUserId().let { if (it != -1) it else 8 }

        QuizAttemptSession.lastAnswerDetails = localDetails
        QuizAttemptSession.lastSubmittedResult = AttemptResultResponse(
            id = uiState.attemptId,
            quizId = QuizAttemptSession.currentQuizId,
            userId = currentUserId,
            score = totalScore,
            maxPossibleScore = maxScore,
            percentage = percentage,
            isPassed = percentage >= 75f,
            status = "completed",
            answers = localDetails
        )

        // 1. Record completed attempt immediately under the authenticated student's userId
        QuizAttemptSession.recordCompletedAttempt(
            userId = currentUserId,
            attemptId = uiState.attemptId,
            quizId = QuizAttemptSession.currentQuizId,
            quizTitle = uiState.quizTitle,
            score = totalScore,
            maxScore = maxScore,
            percentage = percentage,
            isPassed = percentage >= 75f
        )
        PublishedQuizCache.recordCompletedAttempt(currentUserId, QuizAttemptSession.currentQuizId, uiState.attemptId)
        sessionManager.recordCompletedQuizAttempt(currentUserId, QuizAttemptSession.currentQuizId, uiState.attemptId)

        // 2. Increment / maintain the daily fire streak for this specific student
        sessionManager.recordQuizCompletionToday(currentUserId)

        // 3. Submit to backend if connected
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val submissionItems = uiState.questions.map { q ->
                    AnswerSubmissionItem(
                        questionId = q.id,
                        chosenChoiceId = uiState.selectedAnswers[q.id]
                    )
                }
                val request = QuizSubmissionRequest(answers = submissionItems)
                val response = RetrofitClient.apiService.submitQuiz(uiState.attemptId, request)
                if (response.isSuccessful && response.body() != null) {
                    val serverResult = response.body()!!
                    QuizAttemptSession.lastSubmittedResult = serverResult

                    // Update session attempt record with server-generated ID and stats
                    QuizAttemptSession.recordCompletedAttempt(
                        userId = serverResult.userId,
                        attemptId = serverResult.id,
                        quizId = serverResult.quizId,
                        quizTitle = uiState.quizTitle,
                        score = serverResult.score,
                        maxScore = serverResult.maxPossibleScore,
                        percentage = serverResult.percentage,
                        isPassed = serverResult.isPassed
                    )
                    PublishedQuizCache.recordCompletedAttempt(serverResult.userId, serverResult.quizId, serverResult.id)
                    sessionManager.recordCompletedQuizAttempt(serverResult.userId, serverResult.quizId, serverResult.id)

                    if (serverResult.answers.isNotEmpty()) {
                        // Merge choice text into server answer details
                        val enriched = serverResult.answers.map { sDetail ->
                            val q = uiState.questions.firstOrNull { it.id == sDetail.questionId }
                            sDetail.copy(
                                chosenChoiceText = q?.choices?.firstOrNull { it.id == sDetail.chosenChoiceId }?.choiceText,
                                correctChoiceText = q?.choices?.firstOrNull { it.id == sDetail.correctChoiceId }?.choiceText
                            )
                        }
                        QuizAttemptSession.lastAnswerDetails = enriched
                    }
                    withContext(Dispatchers.Main) {
                        uiState = uiState.copy(isSubmitting = false)
                        onSubmitted(serverResult.id)
                    }
                    return@launch
                }
            } catch (_: Exception) {
                // Keep local evaluation
            }

            withContext(Dispatchers.Main) {
                uiState = uiState.copy(isSubmitting = false)
                onSubmitted(uiState.attemptId)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    // =========================================================================
    // SUBJECT-SPECIFIC QUESTION BANKS (Exact MariaDB Schema & IDs)
    // =========================================================================

    // 1. Math Basics: 10 Questions, 10 Minutes (Quiz ID = 9)
    private fun getMathQuestions(): List<QuestionStudentView> {
        val mathList = listOf(
            Triple(7, "What is 2 + 2?", listOf(17 to "3", 18 to "4", 19 to "5", 20 to "6")),
            Triple(8, "What is 15 x 3?", listOf(21 to "35", 22 to "45", 23 to "55", 24 to "60")),
            Triple(9, "What is 100 / 4?", listOf(25 to "20", 26 to "25", 27 to "30", 28 to "15")),
            Triple(10, "Solve for x: x + 7 = 15", listOf(29 to "6", 30 to "7", 31 to "8", 32 to "9")),
            Triple(11, "What is the square root of 64?", listOf(33 to "6", 34 to "7", 35 to "8", 36 to "9")),
            Triple(12, "What is 9 x 9?", listOf(37 to "72", 38 to "81", 39 to "99", 40 to "89")),
            Triple(13, "What is 50% of 240?", listOf(41 to "100", 42 to "110", 43 to "120", 44 to "140")),
            Triple(14, "What is 12 + 28?", listOf(45 to "38", 46 to "40", 47 to "42", 48 to "50")),
            Triple(15, "Solve for y: 2y = 18", listOf(49 to "7", 50 to "8", 51 to "9", 52 to "10")),
            Triple(16, "What is 7 x 8?", listOf(53 to "54", 54 to "56", 55 to "58", 56 to "64"))
        )
        return mathList.mapIndexed { idx, (qId, qText, choices) ->
            QuestionStudentView(
                id = qId,
                quizId = 9,
                questionText = qText,
                questionType = "multiple_choice",
                points = 1.0f,
                orderNum = idx + 1,
                choices = choices.map { (cId, cText) ->
                    ChoiceStudentView(id = cId, questionId = qId, choiceText = cText)
                }
            )
        }
    }

    // 2. Science Quiz: 15 Questions, 15 Minutes (Quiz ID = 10)
    private fun getScienceQuestions(): List<QuestionStudentView> {
        val scienceList = listOf(
            Triple(17, "What planet is known as the Red Planet?", listOf(57 to "Venus", 58 to "Mars", 59 to "Jupiter", 60 to "Saturn")),
            Triple(18, "What is the chemical symbol for water?", listOf(61 to "O2", 62 to "CO2", 63 to "H2O", 64 to "NaCl")),
            Triple(19, "What part of the plant conducts photosynthesis?", listOf(65 to "Leaf", 66 to "Root", 67 to "Stem", 68 to "Flower")),
            Triple(20, "What is the powerhouse of the cell?", listOf(69 to "Nucleus", 70 to "Ribosome", 71 to "Mitochondria", 72 to "Chloroplast")),
            Triple(21, "What gas do humans need to breathe to live?", listOf(73 to "Carbon dioxide", 74 to "Oxygen", 75 to "Nitrogen", 76 to "Hydrogen")),
            Triple(22, "At what temperature Celsius does water boil?", listOf(77 to "90°C", 78 to "100°C", 79 to "110°C", 80 to "120°C")),
            Triple(23, "What is the hardest natural substance on Earth?", listOf(81 to "Gold", 82 to "Iron", 83 to "Diamond", 84 to "Quartz")),
            Triple(24, "What force pulls objects toward the center of the Earth?", listOf(85 to "Magnetism", 86 to "Friction", 87 to "Gravity", 88 to "Inertia")),
            Triple(25, "How many bones are there in an adult human body?", listOf(89 to "186", 90 to "206", 91 to "226", 92 to "246")),
            Triple(26, "What is the center of an atom called?", listOf(93 to "Electron", 94 to "Proton", 95 to "Nucleus", 96 to "Neutron")),
            Triple(27, "Which organ pumps blood throughout the human body?", listOf(97 to "Brain", 98 to "Lungs", 99 to "Heart", 100 to "Liver")),
            Triple(28, "What layer of the Earth do we live on?", listOf(101 to "Mantle", 102 to "Crust", 103 to "Outer Core", 104 to "Inner Core")),
            Triple(29, "What is the chemical symbol for Gold?", listOf(105 to "Ag", 106 to "Au", 107 to "Fe", 108 to "Pb")),
            Triple(30, "Which planet is the largest in our solar system?", listOf(109 to "Earth", 110 to "Saturn", 111 to "Jupiter", 112 to "Neptune")),
            Triple(31, "What speed of light is approximately in vacuum?", listOf(113 to "300,000 km/s", 114 to "150,000 km/s", 115 to "500,000 km/s", 116 to "1,000,000 km/s"))
        )
        return scienceList.mapIndexed { idx, (qId, qText, choices) ->
            QuestionStudentView(
                id = qId,
                quizId = 10,
                questionText = qText,
                questionType = "multiple_choice",
                points = 1.0f,
                orderNum = idx + 1,
                choices = choices.map { (cId, cText) ->
                    ChoiceStudentView(id = cId, questionId = qId, choiceText = cText)
                }
            )
        }
    }

    // 3. General Knowledge Quiz: 20 Questions, 15 Minutes (Quiz ID = 11)
    private fun getGeneralKnowledgeQuestions(): List<QuestionStudentView> {
        val generalList = listOf(
            Triple(32, "What is the capital city of France?", listOf(117 to "Berlin", 118 to "Madrid", 119 to "Paris", 120 to "Rome")),
            Triple(33, "Which ocean is the largest on Earth?", listOf(121 to "Atlantic", 122 to "Indian", 123 to "Pacific", 124 to "Arctic")),
            Triple(34, "Who painted the Mona Lisa?", listOf(125 to "Vincent van Gogh", 126 to "Pablo Picasso", 127 to "Leonardo da Vinci", 128 to "Claude Monet")),
            Triple(35, "What is the national currency of Japan?", listOf(129 to "Won", 130 to "Yuan", 131 to "Yen", 132 to "Baht")),
            Triple(36, "In which country are the Great Pyramids of Giza located?", listOf(133 to "Greece", 134 to "Egypt", 135 to "Turkey", 136 to "Jordan")),
            Triple(37, "What is the tallest mountain in the world?", listOf(137 to "K2", 138 to "Kangchenjunga", 139 to "Mount Everest", 140 to "Lhotse")),
            Triple(38, "Which continent is known as the Dark Continent?", listOf(141 to "Asia", 142 to "Africa", 143 to "South America", 144 to "Europe")),
            Triple(39, "How many days are in a leap year?", listOf(145 to "364", 146 to "365", 147 to "366", 148 to "367")),
            Triple(40, "What is the longest river in the world?", listOf(149 to "Amazon", 150 to "Nile", 151 to "Yangtze", 152 to "Mississippi")),
            Triple(41, "Who wrote the play Romeo and Juliet?", listOf(153 to "Charles Dickens", 154 to "Mark Twain", 155 to "William Shakespeare", 156 to "Jane Austen")),
            Triple(42, "Which country is known as the Land of the Rising Sun?", listOf(157 to "China", 158 to "Japan", 159 to "South Korea", 160 to "Thailand")),
            Triple(43, "What is the smallest country in the world by area?", listOf(161 to "Monaco", 162 to "Vatican City", 163 to "San Marino", 164 to "Liechtenstein")),
            Triple(44, "What primary colors are on the flag of the United Nations?", listOf(165 to "Red and White", 166 to "Blue and White", 167 to "Green and White", 168 to "Yellow and Blue")),
            Triple(45, "How many continents are there on Earth?", listOf(169 to "5", 170 to "6", 171 to "7", 172 to "8")),
            Triple(46, "Which instrument has 88 keys?", listOf(173 to "Guitar", 174 to "Piano", 175 to "Violin", 176 to "Flute")),
            Triple(47, "What is the capital city of Australia?", listOf(177 to "Sydney", 178 to "Melbourne", 179 to "Canberra", 180 to "Brisbane")),
            Triple(48, "Who was the first person to step on the Moon?", listOf(181 to "Buzz Aldrin", 182 to "Neil Armstrong", 183 to "Yuri Gagarin", 184 to "Michael Collins")),
            Triple(49, "What is the largest mammal on Earth?", listOf(185 to "African Elephant", 186 to "Blue Whale", 187 to "Giraffe", 188 to "Hippopotamus")),
            Triple(50, "In which sport do you score a touchdown?", listOf(189 to "Basketball", 190 to "Soccer", 191 to "American Football", 192 to "Baseball")),
            Triple(51, "What is the main language spoken in Brazil?", listOf(193 to "Spanish", 194 to "Portuguese", 195 to "French", 196 to "English"))
        )
        return generalList.mapIndexed { idx, (qId, qText, choices) ->
            QuestionStudentView(
                id = qId,
                quizId = 11,
                questionText = qText,
                questionType = "multiple_choice",
                points = 1.0f,
                orderNum = idx + 1,
                choices = choices.map { (cId, cText) ->
                    ChoiceStudentView(id = cId, questionId = qId, choiceText = cText)
                }
            )
        }
    }

    // Correct Answer Key Map matching MariaDB choices
    private fun getCorrectChoiceId(questionId: Int): Int? {
        return when (questionId) {
            // Math Basics (Quiz 9)
            7 -> 18   // "4"
            8 -> 22   // "45"
            9 -> 26   // "25"
            10 -> 31  // "8"
            11 -> 35  // "8"
            12 -> 38  // "81"
            13 -> 43  // "120"
            14 -> 46  // "40"
            15 -> 51  // "9"
            16 -> 54  // "56"

            // Science Quiz (Quiz 10)
            17 -> 58  // "Mars"
            18 -> 63  // "H2O"
            19 -> 65  // "Leaf"
            20 -> 71  // "Mitochondria"
            21 -> 74  // "Oxygen"
            22 -> 78  // "100°C"
            23 -> 83  // "Diamond"
            24 -> 87  // "Gravity"
            25 -> 90  // "206"
            26 -> 95  // "Nucleus"
            27 -> 99  // "Heart"
            28 -> 102 // "Crust"
            29 -> 106 // "Au"
            30 -> 111 // "Jupiter"
            31 -> 113 // "300,000 km/s"

            // General Knowledge (Quiz 11)
            32 -> 119 // "Paris"
            33 -> 123 // "Pacific"
            34 -> 127 // "Leonardo da Vinci"
            35 -> 131 // "Yen"
            36 -> 134 // "Egypt"
            37 -> 139 // "Mount Everest"
            38 -> 142 // "Africa"
            39 -> 147 // "366"
            40 -> 150 // "Nile"
            41 -> 155 // "William Shakespeare"
            42 -> 158 // "Japan"
            43 -> 162 // "Vatican City"
            44 -> 166 // "Blue and White"
            45 -> 171 // "7"
            46 -> 174 // "Piano"
            47 -> 179 // "Canberra"
            48 -> 182 // "Neil Armstrong"
            49 -> 186 // "Blue Whale"
            50 -> 191 // "American Football"
            51 -> 194 // "Portuguese"

            else -> null
        }
    }
}
