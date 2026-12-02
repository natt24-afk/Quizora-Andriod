package com.example.quizora.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

/**
 * Data Access Object (DAO) for local Quizora SQLite cache operations.
 */
@Dao
interface QuizoraDao {

    @Query("SELECT * FROM cached_quizzes ORDER BY id DESC")
    suspend fun getAllQuizzes(): List<CachedQuizEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizzes(quizzes: List<CachedQuizEntity>)

    @Query("DELETE FROM cached_quizzes")
    suspend fun clearQuizzes()

    @Transaction
    suspend fun replaceQuizzes(quizzes: List<CachedQuizEntity>) {
        clearQuizzes()
        if (quizzes.isNotEmpty()) {
            insertQuizzes(quizzes)
        }
    }

    @Query("SELECT * FROM cached_categories ORDER BY id ASC")
    suspend fun getAllCategories(): List<CachedCategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CachedCategoryEntity>)

    @Query("DELETE FROM cached_categories")
    suspend fun clearCategories()

    @Transaction
    suspend fun replaceCategories(categories: List<CachedCategoryEntity>) {
        clearCategories()
        if (categories.isNotEmpty()) {
            insertCategories(categories)
        }
    }

    @Query("SELECT * FROM cached_history WHERE userId = :userId ORDER BY attemptId DESC")
    suspend fun getHistoryForUser(userId: Int): List<CachedHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(items: List<CachedHistoryEntity>)

    @Query("DELETE FROM cached_history WHERE userId = :userId")
    suspend fun clearHistoryForUser(userId: Int)

    @Transaction
    suspend fun replaceHistoryForUser(userId: Int, items: List<CachedHistoryEntity>) {
        clearHistoryForUser(userId)
        if (items.isNotEmpty()) {
            insertHistory(items)
        }
    }
}
