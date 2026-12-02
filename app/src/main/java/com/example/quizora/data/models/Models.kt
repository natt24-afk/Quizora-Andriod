package com.example.quizora.data.models

import com.google.gson.annotations.SerializedName

// 1. Common Pagination Wrapper (Matches FastAPI PaginatedResponse[T])
data class PaginatedResponse<T>(
    @SerializedName("items") val items: List<T>,
    @SerializedName("total") val total: Int,
    @SerializedName("page") val page: Int,
    @SerializedName("size") val size: Int,
    @SerializedName("pages") val pages: Int
)

// 2. Generic Message Response (Matches MessageResponse)
data class MessageResponse(
    @SerializedName("message") val message: String,
    @SerializedName("detail") val detail: String? = null
)

// 3. Auth & User Models (Matches TokenResponse & UserResponse)
data class TokenResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("username") val username: String,
    @SerializedName("role") val role: String
)

data class UserResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("school_id") val schoolId: String?,
    @SerializedName("role") val role: String,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("created_at") val createdAt: String? = null
)

// 4. Category Model (Matches CategoryResponse)
data class CategoryResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String?
)

// 5. Quiz Models (Matches QuizResponse & QuizCreate)
data class QuizResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("creator_id") val creatorId: Int,
    @SerializedName("time_limit_minutes") val timeLimitMinutes: Int,
    @SerializedName("passing_score") val passingScore: Float,
    @SerializedName("is_published") val isPublished: Boolean,
    @SerializedName("created_at") val createdAt: String? = null
)

data class QuizCreateRequest(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("time_limit_minutes") val timeLimitMinutes: Int = 30,
    @SerializedName("passing_score") val passingScore: Float = 70.0f,
    @SerializedName("is_published") val isPublished: Boolean = true
)

// 6. Question & Student View Models (Zero Answer Leakage)
data class ChoiceStudentView(
    @SerializedName("id") val id: Int,
    @SerializedName("question_id") val questionId: Int,
    @SerializedName("choice_text") val choiceText: String
)

data class QuestionStudentView(
    @SerializedName("id") val id: Int,
    @SerializedName("quiz_id") val quizId: Int,
    @SerializedName("question_text") val questionText: String,
    @SerializedName("question_type") val questionType: String,
    @SerializedName("points") val points: Float,
    @SerializedName("order_num") val orderNum: Int,
    @SerializedName("choices") val choices: List<ChoiceStudentView>
)

// 7. Quiz Attempt & Submission Models
data class AttemptStartRequest(
    @SerializedName("quiz_id") val quizId: Int,
    @SerializedName("user_id") val userId: Int
)

data class AttemptStartResponse(
    @SerializedName("attempt_id") val attemptId: Int,
    @SerializedName("quiz_id") val quizId: Int,
    @SerializedName("quiz_title") val quizTitle: String,
    @SerializedName("time_limit_minutes") val timeLimitMinutes: Int,
    @SerializedName("total_questions") val totalQuestions: Int,
    @SerializedName("questions") val questions: List<QuestionStudentView>
)

data class AnswerSubmissionItem(
    @SerializedName("question_id") val questionId: Int,
    @SerializedName("chosen_choice_id") val chosenChoiceId: Int?
)

data class QuizSubmissionRequest(
    @SerializedName("answers") val answers: List<AnswerSubmissionItem>
)

data class AnswerResultDetail(
    @SerializedName("question_id") val questionId: Int,
    @SerializedName("question_text") val questionText: String,
    @SerializedName("chosen_choice_id") val chosenChoiceId: Int?,
    @SerializedName("correct_choice_id") val correctChoiceId: Int?,
    @SerializedName("is_correct") val isCorrect: Boolean,
    @SerializedName("points_awarded") val pointsAwarded: Float,
    @SerializedName("max_points") val maxPoints: Float,
    @SerializedName("chosen_choice_text") val chosenChoiceText: String? = null,
    @SerializedName("correct_choice_text") val correctChoiceText: String? = null
)

data class AttemptResultResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("quiz_id") val quizId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("score") val score: Float,
    @SerializedName("max_possible_score") val maxPossibleScore: Float,
    @SerializedName("percentage") val percentage: Float,
    @SerializedName("is_passed") val isPassed: Boolean,
    @SerializedName("status") val status: String,
    @SerializedName("started_at") val startedAt: String? = null,
    @SerializedName("completed_at") val completedAt: String? = null,
    @SerializedName("answers") val answers: List<AnswerResultDetail> = emptyList()
)

data class AttemptSummaryResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("quiz_id") val quizId: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("score") val score: Float,
    @SerializedName("max_possible_score") val maxPossibleScore: Float,
    @SerializedName("percentage") val percentage: Float,
    @SerializedName("is_passed") val isPassed: Boolean,
    @SerializedName("status") val status: String,
    @SerializedName("started_at") val startedAt: String? = null,
    @SerializedName("completed_at") val completedAt: String? = null,
    @SerializedName("quiz_title") val quizTitle: String? = null
)

// ==========================================
// 8. TEACHER PORTAL & CRUD MODELS
// ==========================================

data class QuizUpdateRequest(
    @SerializedName("title") val title: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("category_id") val categoryId: Int? = null,
    @SerializedName("time_limit_minutes") val timeLimitMinutes: Int? = null,
    @SerializedName("passing_score") val passingScore: Float? = null,
    @SerializedName("is_published") val isPublished: Boolean? = null
)

data class ChoiceCreateRequest(
    @SerializedName("choice_text") val choiceText: String,
    @SerializedName("is_correct") val isCorrect: Boolean
)

data class ChoiceResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("question_id") val questionId: Int,
    @SerializedName("choice_text") val choiceText: String,
    @SerializedName("is_correct") val isCorrect: Boolean
)

data class QuestionCreateRequest(
    @SerializedName("quiz_id") val quizId: Int,
    @SerializedName("question_text") val questionText: String,
    @SerializedName("question_type") val questionType: String = "multiple_choice",
    @SerializedName("points") val points: Float = 1.0f,
    @SerializedName("order_num") val orderNum: Int = 1,
    @SerializedName("choices") val choices: List<ChoiceCreateRequest>
)

data class QuestionUpdateRequest(
    @SerializedName("question_text") val questionText: String? = null,
    @SerializedName("question_type") val questionType: String? = null,
    @SerializedName("points") val points: Float? = null,
    @SerializedName("order_num") val orderNum: Int? = null,
    @SerializedName("choices") val choices: List<ChoiceCreateRequest>? = null
)

data class QuestionDetailResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("quiz_id") val quizId: Int,
    @SerializedName("question_text") val questionText: String,
    @SerializedName("question_type") val questionType: String,
    @SerializedName("points") val points: Float,
    @SerializedName("order_num") val orderNum: Int,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("choices") val choices: List<ChoiceResponse> = emptyList()
)

data class RecentActivityItem(
    @SerializedName("attempt_id") val attemptId: Int,
    @SerializedName("student_id") val studentId: Int,
    @SerializedName("student_name") val studentName: String,
    @SerializedName("student_email") val studentEmail: String,
    @SerializedName("quiz_id") val quizId: Int,
    @SerializedName("quiz_title") val quizTitle: String,
    @SerializedName("score") val score: Float,
    @SerializedName("max_score") val maxScore: Float,
    @SerializedName("percentage") val percentage: Float,
    @SerializedName("is_passed") val isPassed: Boolean,
    @SerializedName("completed_at") val completedAt: String? = null,
    @SerializedName("time_ago") val timeAgo: String = ""
)

data class TeacherDashboardStatsResponse(
    @SerializedName("total_quizzes") val totalQuizzes: Int,
    @SerializedName("total_students") val totalStudents: Int,
    @SerializedName("passing_rate_percentage") val passingRatePercentage: Float,
    @SerializedName("recent_activity") val recentActivity: List<RecentActivityItem> = emptyList()
)

data class UserUpdateRequest(
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("school_id") val schoolId: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("password") val password: String? = null,
    @SerializedName("is_active") val isActive: Boolean? = null
)