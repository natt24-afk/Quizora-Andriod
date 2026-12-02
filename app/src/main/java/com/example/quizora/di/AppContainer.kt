package com.example.quizora.di

import android.content.Context
import com.example.quizora.data.local.SessionManager
import com.example.quizora.data.local.db.QuizoraDao
import com.example.quizora.data.local.db.QuizoraDatabase
import com.example.quizora.data.remote.QuizoraApiService
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.data.repository.QuizoraRepository

/**
 * Manual Dependency Injection container providing shared singletons for ViewModels and Repositories.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: QuizoraDatabase by lazy {
        QuizoraDatabase.getInstance(appContext)
    }

    val quizoraDao: QuizoraDao by lazy {
        database.quizoraDao()
    }

    val apiService: QuizoraApiService by lazy {
        RetrofitClient.apiService
    }

    val sessionManager: SessionManager by lazy {
        SessionManager(appContext)
    }

    val quizoraRepository: QuizoraRepository by lazy {
        QuizoraRepository(
            apiService = apiService,
            dao = quizoraDao,
            sessionManager = sessionManager
        )
    }
}
