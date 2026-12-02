package com.example.quizora.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    /**
     * In Android Emulators, 10.0.2.2 points directly to your PC's 127.0.0.1 (FastAPI).
     * Note: If you ever test on a physical phone via Wi-Fi, change 10.0.2.2 to your PC's Wi-Fi IP.
     */
    private const val BASE_URL = "http://127.0.0.1:8000/api/v1/"
    val DISPLAY_SERVER_URL: String
        get() = BASE_URL.substringBefore("/api/")

    // 1. OkHttp Logging Interceptor (BASIC avoids buffering/printing large JSON bodies on main/IO threads)
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    // 2. OkHttpClient with timeouts
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()

    // 3. Retrofit Builder
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // 4. Public API Service Instance
    val apiService: QuizoraApiService by lazy {
        retrofit.create(QuizoraApiService::class.java)
    }
}