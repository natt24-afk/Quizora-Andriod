package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.QuizoraOrangeDark
import com.example.quizora.ui.theme.QuizoraTextDark
import com.example.quizora.ui.viewmodel.QuizAttemptViewModel

@Composable
fun QuizAttemptScreen(
    quizId: Int,
    navController: NavController,
    quizAttemptViewModel: QuizAttemptViewModel = viewModel()
) {
    val state = quizAttemptViewModel.uiState

    LaunchedEffect(quizId) {
        quizAttemptViewModel.initialize(quizId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFDF9))
    ) {
        // =============================================================
        // 1. FULL-SCREEN ORGANIC ORANGE BACKGROUND ACCENTS
        // =============================================================
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            // ---------------------------------------------------------
            // A. TOP RIGHT ORGANIC CURVES (Behind Status Bar)
            // ---------------------------------------------------------
            val topCenter = Offset(size.width * 0.92f, size.height * 0.04f)
            // Outer soft glow layer
            drawCircle(
                color = Color(0xFFFFB347).copy(alpha = 0.35f),
                radius = size.width * 0.54f,
                center = topCenter
            )
            // Inner vibrant warm orange circle
            drawCircle(
                color = Color(0xFFFF9F1C),
                radius = size.width * 0.38f,
                center = topCenter
            )

            // ---------------------------------------------------------
            // B. BOTTOM ORGANIC CURVES (Layered Rolling Mounds)
            // ---------------------------------------------------------
            // Tier 1: Soft apricot/peach background curves
            drawCircle(
                color = Color(0xFFFFB347).copy(alpha = 0.35f),
                radius = size.height * 0.24f,
                center = Offset(size.width * 0.06f, size.height * 1.05f)
            )
            drawCircle(
                color = Color(0xFFFFB347).copy(alpha = 0.35f),
                radius = size.height * 0.23f,
                center = Offset(size.width * 0.94f, size.height * 1.05f)
            )

            // Tier 2: Foreground solid vibrant orange mounds
            drawCircle(
                color = Color(0xFFFF9F1C),
                radius = size.height * 0.19f,
                center = Offset(size.width * 0.16f, size.height * 1.06f)
            )
            drawCircle(
                color = Color(0xFFFF9F1C),
                radius = size.height * 0.18f,
                center = Offset(size.width * 0.85f, size.height * 1.06f)
            )
        }

        // =============================================================
        // 2. MAIN FOREGROUND CONTENT
        // =============================================================
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // =============================================================
            // TOP BAR: Frosted Back Button & Aesthetic Header Typography
            // =============================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sleek Frosted Back Button
                Surface(
                    onClick = { navController.popBackStack() },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.85f),
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, Color(0xFFF2E6D8)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = QuizoraTextDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Aesthetic Header Title (Black/ExtraBold SansSerif with subtle letter spacing)
                Text(
                    text = state.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-0.3).sp,
                    color = QuizoraTextDark
                )

                Spacer(modifier = Modifier.weight(1f))

                // Counterbalance spacer to keep title mathematically centered
                Spacer(modifier = Modifier.size(42.dp))
            }

            // Main Centered Content (Hero Card + Action Buttons)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // =============================================================
                // 3. HERO PREVIEW CARD (Multi-Stop Gradient & Aesthetic Info)
                // =============================================================
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 345.dp),
                    shape = RoundedCornerShape(32.dp),
                    shadowElevation = 5.dp,
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.65f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFFFE5B4), // Soft warm peach at top
                                        Color(0xFFFFB852), // Warm vibrant amber
                                        Color(0xFFFFA726)  // Rich golden orange at bottom
                                    )
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 26.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // Layered Dual Halo Glow behind Subject Icon
                            Box(contentAlignment = Alignment.Center) {
                                Surface(
                                    modifier = Modifier.size(122.dp),
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.25f)
                                ) {}

                                Surface(
                                    modifier = Modifier.size(104.dp),
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.72f),
                                    shadowElevation = 2.dp
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = state.iconRes),
                                            contentDescription = state.title,
                                            modifier = Modifier.size(72.dp)
                                        )
                                    }
                                }
                            }

                            if (state.creatorName.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.75f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Person,
                                            contentDescription = null,
                                            tint = QuizoraOrangeDark,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "By ${state.creatorName}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = QuizoraTextDark
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Metric Pills Row: Questions & Time Limit
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.68f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Quiz,
                                            contentDescription = null,
                                            tint = QuizoraOrangeDark,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${state.questionCount} Questions",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = QuizoraTextDark
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.68f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Timer,
                                            contentDescription = null,
                                            tint = QuizoraOrangeDark,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${state.timeLimitMinutes} Min",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.SansSerif,
                                            color = QuizoraTextDark
                                        )
                                    }
                                }
                            }

                            // Aesthetic Frosted Description Card
                            if (state.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.White.copy(alpha = 0.50f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.78f))
                                ) {
                                    Text(
                                        text = state.description,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = QuizoraTextDark.copy(alpha = 0.88f),
                                        textAlign = TextAlign.Center,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                val completedId = state.completedAttemptId
                val bannerText = when {
                    completedId != null -> "You have already completed this quiz. Each quiz can only be taken once."
                    state.errorMessage != null -> state.errorMessage
                    state.questionCount == 0 -> "This quiz does not have any questions yet."
                    else -> null
                }

                if (bannerText != null) {
                    val isDoneBanner = completedId != null
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDoneBanner) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        border = BorderStroke(
                            1.dp,
                            if (isDoneBanner) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
                        )
                    ) {
                        Text(
                            text = bannerText,
                            color = if (isDoneBanner) Color(0xFF2E7D32) else Color(0xFFC62828),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // =============================================================
                // 4. PRIMARY BUTTON: "Start Quiz" or "View Result" (if already completed)
                // =============================================================
                val canPress = if (completedId != null) {
                    true
                } else {
                    !state.isStarting && state.questionCount > 0
                }
                Surface(
                    onClick = {
                        if (completedId != null) {
                            navController.navigate(Screen.Result.createRoute(completedId))
                        } else {
                            quizAttemptViewModel.startQuiz { attemptId ->
                                navController.navigate(Screen.QuizTaking.createRoute(attemptId))
                            }
                        }
                    },
                    shape = CircleShape,
                    color = when {
                        completedId != null -> Color(0xFF2E7D32)
                        canPress -> Color(0xFF1E1E1E)
                        else -> Color(0xFF9E9E9E)
                    },
                    shadowElevation = if (canPress) 4.dp else 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = canPress
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.isStarting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = when {
                                    completedId != null -> "View Result"
                                    state.questionCount > 0 -> "Start Quiz"
                                    else -> "No Questions Yet"
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // =============================================================
                // 5. SECONDARY BUTTON: "Back to Home"
                // =============================================================
                TextButton(
                    onClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                ) {
                    Text(
                        text = "Back to Home",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF333333)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
