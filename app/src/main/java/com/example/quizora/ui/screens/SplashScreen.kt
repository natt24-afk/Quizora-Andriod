package com.example.quizora.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.quizora.R
import com.example.quizora.data.local.SessionManager
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.QuizoraBackground
import com.example.quizora.ui.theme.QuizoraOrangeDark
import com.example.quizora.ui.theme.QuizoraOrangeLight
import com.example.quizora.ui.theme.QuizoraOrangePrimary
import com.example.quizora.ui.theme.QuizoraTextGray
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val scale = remember { Animatable(0.75f) }

    // Smooth bounce entrance + 2.5s timer
    LaunchedEffect(key1 = true) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 900,
                easing = FastOutSlowInEasing
            )
        )
        delay(1600)

        // Session check: If logged in, go straight to Home (or Teacher Dashboard)
        if (sessionManager.isLoggedIn()) {
            val role = sessionManager.getUserRole()
            if (role.equals("teacher", ignoreCase = true) || role.equals("admin", ignoreCase = true)) {
                navController.navigate(Screen.TeacherDashboard.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            } else {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            }
        } else {
            navController.navigate(Screen.Welcome.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(QuizoraBackground)
    ) {
        // 1. Top-Right Organic Orange Blob (Matches Mockup Screen 1)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .align(Alignment.TopEnd)
        ) {
            val path = Path().apply {
                moveTo(size.width * 0.35f, 0f)
                cubicTo(
                    size.width * 0.45f, size.height * 0.45f,
                    size.width * 0.70f, size.height * 0.85f,
                    size.width, size.height * 0.55f
                )
                lineTo(size.width, 0f)
                close()
            }
            drawPath(path = path, color = QuizoraOrangeLight)
        }

        // 2. Bottom-Left Fluid Wave (Matches Mockup Screen 1)
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(300.dp)
                .align(Alignment.BottomStart)
        ) {
            val path = Path().apply {
                moveTo(0f, size.height * 0.30f)
                cubicTo(
                    size.width * 0.65f, size.height * 0.35f,
                    size.width * 0.90f, size.height * 0.80f,
                    size.width * 0.40f, size.height
                )
                lineTo(0f, size.height)
                close()
            }
            drawPath(path = path, color = QuizoraOrangeLight)
        }

        // 3. Bottom-Right Organic Accent Blob (Matches Mockup Screen 1)
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.45f)
                .height(180.dp)
                .align(Alignment.BottomEnd)
        ) {
            val path = Path().apply {
                moveTo(size.width, size.height * 0.25f)
                cubicTo(
                    size.width * 0.35f, size.height * 0.35f,
                    size.width * 0.20f, size.height * 0.80f,
                    size.width * 0.50f, size.height
                )
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path = path, color = QuizoraOrangePrimary)
        }

        // 4. Center Hero: Logo with Sparkles & "QUIZORA"
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .scale(scale.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.quizora_playful_quiz_sparkle_logo),
                contentDescription = "Quizora Logo",
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(260.dp),
                contentScale = ContentScale.Fit
            )
        }

        // 5. Bottom Loading Indicator & Subtitle
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = QuizoraOrangePrimary,
                trackColor = Color(0xFFFFE0B2),
                modifier = Modifier.size(32.dp),
                strokeWidth = 3.dp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Loading...",
                fontSize = 14.sp,
                color = QuizoraTextGray,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            )
        }
    }
}