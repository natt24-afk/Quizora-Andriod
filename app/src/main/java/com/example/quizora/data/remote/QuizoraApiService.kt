package com.example.quizora.data.remote

import com.example.quizora.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface QuizoraApiService {

    // ==========================================
    // 1. AUTHENTICATION & PROFILE
    // ==========================================

    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<TokenResponse>

    @POST("auth/register")
    suspend fun register(
        @Body request: Map<String, String>
    ): Response<UserResponse>

    @GET("auth/me")
    suspend fun getProfile(
        @Header("Authorization") bearerToken: String
    ): Response<UserResponse>

    // ==========================================
    // 2. CATEGORIES
    // ==========================================

    @GET("categories/")
    suspend fun getCategories(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 50
    ): Response<PaginatedResponse<CategoryResponse>>

    // ==========================================
    // 3. QUIZZES (Browse & Search)
    // ==========================================

    @GET("quizzes/")
    suspend fun getQuizzes(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20,
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: Int? = null,
        @Query("is_published") isPublished: Boolean? = true
    ): Response<PaginatedResponse<QuizResponse>>

    @GET("quizzes/{quiz_id}")
    suspend fun getQuizById(
        @Path("quiz_id") quizId: Int
    ): Response<QuizResponse>

    @POST("quizzes/")
    suspend fun createQuiz(
        @Header("Authorization") bearerToken: String,
        @Body quiz: QuizCreateRequest
    ): Response<QuizResponse>

    @PUT("quizzes/{quiz_id}")
    suspend fun updateQuiz(
        @Header("Authorization") bearerToken: String,
        @Path("quiz_id") quizId: Int,
        @Body quiz: QuizUpdateRequest
    ): Response<QuizResponse>

    @DELETE("quizzes/{quiz_id}")
    suspend fun deleteQuiz(
        @Header("Authorization") bearerToken: String,
        @Path("quiz_id") quizId: Int
    ): Response<Unit>

    // ==========================================
    // 4. QUESTIONS CRUD (Teacher Portal)
    // ==========================================

    @GET("questions/quiz/{quiz_id}")
    suspend fun getQuizQuestions(
        @Path("quiz_id") quizId: Int
    ): Response<List<QuestionDetailResponse>>

    @POST("questions/")
    suspend fun createQuestion(
        @Header("Authorization") bearerToken: String,
        @Body request: QuestionCreateRequest
    ): Response<QuestionDetailResponse>

    @PUT("questions/{question_id}")
    suspend fun updateQuestion(
        @Header("Authorization") bearerToken: String,
        @Path("question_id") questionId: Int,
        @Body request: QuestionUpdateRequest
    ): Response<QuestionDetailResponse>

    @DELETE("questions/{question_id}")
    suspend fun deleteQuestion(
        @Header("Authorization") bearerToken: String,
        @Path("question_id") questionId: Int
    ): Response<Unit>

    // ==========================================
    // 5. USER & STUDENT MANAGEMENT
    // ==========================================

    @GET("users/")
    suspend fun getUsers(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 50,
        @Query("role") role: String? = null,
        @Query("search") search: String? = null
    ): Response<PaginatedResponse<UserResponse>>

    @GET("users/{user_id}")
    suspend fun getUserById(
        @Path("user_id") userId: Int
    ): Response<UserResponse>

    @PUT("users/{user_id}")
    suspend fun updateUser(
        @Path("user_id") userId: Int,
        @Body request: UserUpdateRequest
    ): Response<UserResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<MessageResponse>

    // ==========================================
    // 6. TEACHER DASHBOARD ANALYTICS
    // ==========================================

    @GET("teacher/dashboard")
    suspend fun getTeacherDashboard(
        @Header("Authorization") bearerToken: String
    ): Response<TeacherDashboardStatsResponse>

    // ==========================================
    // 7. QUIZ PARTICIPATION & GRADING
    // ==========================================

    @POST("attempts/start")
    suspend fun startQuiz(
        @Body request: AttemptStartRequest
    ): Response<AttemptStartResponse>

    @POST("attempts/{attempt_id}/submit")
    suspend fun submitQuiz(
        @Path("attempt_id") attemptId: Int,
        @Body request: QuizSubmissionRequest
    ): Response<AttemptResultResponse>

    @GET("attempts/{attempt_id}")
    suspend fun getAttemptResult(
        @Path("attempt_id") attemptId: Int
    ): Response<AttemptResultResponse>

    @GET("attempts/user/{user_id}")
    suspend fun getUserAttempts(
        @Path("user_id") userId: Int,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 50
    ): Response<PaginatedResponse<AttemptSummaryResponse>>
}