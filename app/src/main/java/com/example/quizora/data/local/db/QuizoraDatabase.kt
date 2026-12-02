package com.example.quizora.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room Persistence Database for local caching of quizzes, categories, and student attempt history.
 */
@Database(
    entities = [
        CachedQuizEntity::class,
        CachedCategoryEntity::class,
        CachedHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class QuizoraDatabase : RoomDatabase() {

    abstract fun quizoraDao(): QuizoraDao

    companion object {
        @Volatile
        private var INSTANCE: QuizoraDatabase? = null

        fun getInstance(context: Context): QuizoraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuizoraDatabase::class.java,
                    "quizora_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
