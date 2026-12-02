package com.example.quizora.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.quizora.data.models.CategoryResponse
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.ui.viewmodel.HistoryItemUiModel

/**
 * Room Entity caching published quizzes retrieved from the FastAPI backend.
 */
@Entity(tableName = "cached_quizzes")
data class CachedQuizEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String?,
    val categoryId: Int,
    val creatorId: Int,
    val timeLimitMinutes: Int,
    val passingScore: Float,
    val isPublished: Boolean,
    val createdAt: String?,
    val questionCount: Int = 0,
    val creatorName: String = "",
    val categoryName: String = ""
) {
    fun toModel(): QuizResponse = QuizResponse(
        id = id,
        title = title,
        description = description,
        categoryId = categoryId,
        creatorId = creatorId,
        timeLimitMinutes = timeLimitMinutes,
        passingScore = passingScore,
        isPublished = isPublished,
        createdAt = createdAt
    )

    companion object {
        fun fromModel(
            quiz: QuizResponse,
            questionCount: Int = 0,
            creatorName: String = "",
            categoryName: String = ""
        ): CachedQuizEntity = CachedQuizEntity(
            id = quiz.id,
            title = quiz.title,
            description = quiz.description,
            categoryId = quiz.categoryId,
            creatorId = quiz.creatorId,
            timeLimitMinutes = quiz.timeLimitMinutes,
            passingScore = quiz.passingScore,
            isPublished = quiz.isPublished,
            createdAt = quiz.createdAt,
            questionCount = questionCount,
            creatorName = creatorName,
            categoryName = categoryName
        )
    }
}

/**
 * Room Entity caching quiz categories retrieved from the FastAPI backend.
 */
@Entity(tableName = "cached_categories")
data class CachedCategoryEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String?
) {
    fun toModel(): CategoryResponse = CategoryResponse(
        id = id,
        name = name,
        description = description
    )

    companion object {
        fun fromModel(category: CategoryResponse): CachedCategoryEntity = CachedCategoryEntity(
            id = category.id,
            name = category.name,
            description = category.description
        )
    }
}

/**
 * Room Entity caching completed student quiz attempts per userId.
 */
@Entity(tableName = "cached_history")
data class CachedHistoryEntity(
    @PrimaryKey val attemptId: Int,
    val userId: Int,
    val quizId: Int,
    val quizTitle: String,
    val scoreText: String,
    val dateText: String,
    val isPassed: Boolean
) {
    fun toUiModel(): HistoryItemUiModel = HistoryItemUiModel(
        attemptId = attemptId,
        quizId = quizId,
        quizTitle = quizTitle,
        scoreText = scoreText,
        dateText = dateText,
        isPassed = isPassed
    )

    companion object {
        fun fromUiModel(userId: Int, item: HistoryItemUiModel): CachedHistoryEntity =
            CachedHistoryEntity(
                attemptId = item.attemptId,
                userId = userId,
                quizId = item.quizId,
                quizTitle = item.quizTitle,
                scoreText = item.scoreText,
                dateText = item.dateText,
                isPassed = item.isPassed
            )
    }
}
