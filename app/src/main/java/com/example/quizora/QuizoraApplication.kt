package com.example.quizora

import android.app.Application
import com.example.quizora.di.AppContainer

/**
 * Application subclass initializing the Quizora Dependency Injection container.
 */
class QuizoraApplication : Application() {
    val appContainer: AppContainer by lazy {
        AppContainer(this)
    }
}
