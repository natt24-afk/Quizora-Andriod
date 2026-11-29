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

    // ==========================================
    // 4. QUIZ PARTICIPATION & GRADING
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