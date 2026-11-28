package com.example.quizora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.quizora.ui.theme.QuizoraTheme
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.example.quizora.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    QuizoraTheme {
        Greeting("Android")
    }
}



