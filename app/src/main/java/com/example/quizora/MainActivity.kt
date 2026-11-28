package com.example.quizora

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.ui.navigation.AppNavGraph
import com.example.quizora.ui.theme.QuizoraTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Test FastAPI Backend Connectivity
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getCategories()
                if (response.isSuccessful) {
                    Log.d("QUIZORA_API", "Connected! Status: ${response.code()} | Categories: ${response.body()?.items?.size}")
                } else {
                    Log.e("QUIZORA_API", "Server responded with error: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("QUIZORA_API", "Connection failed: ${e.message}", e)
            }
        }

        enableEdgeToEdge()
        setContent {
            QuizoraTheme {
                val navController = rememberNavController()
                AppNavGraph(navController = navController)
            }
        }
    }
}