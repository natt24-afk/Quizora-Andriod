package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.data.local.SessionManager
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.QuizoraOrangePrimary
import com.example.quizora.ui.theme.QuizoraTextDark
import com.example.quizora.ui.viewmodel.ResultViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    attemptId: Int,
    navController: NavController,
    resultViewModel: ResultViewModel = viewModel()
) {
    val state = resultViewModel.uiState
    val context = LocalContext.current
    val isTeacher = remember { SessionManager(context).isTeacherOrAdmin() }

    LaunchedEffect(attemptId) {
        resultViewModel.initialize(attemptId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFDF9))
    ) {
        // =============================================================
        // 1. TOP & BOTTOM ORGANIC ORANGE BACKGROUND ACCENTS
        // =============================================================
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top Right Curve (Behind Status Bar)
            val topCenter = Offset(size.width * 0.94f, size.height * 0.04f)
            drawCircle(
                color = Color(0xFFFFB347).copy(alpha = 0.35f),
                radius = size.width * 0.54f,
                center = topCenter
            )
            drawCircle(
                color = Color(0xFFFF9F1C),
                radius = size.width * 0.38f,
                center = topCenter
            )

            // Bottom subtle organic mound
            drawCircle(
                color = Color(0xFFFFB347).copy(alpha = 0.30f),
                radius = size.height * 0.16f,
                center = Offset(size.width * 0.50f, size.height * 1.08f)
            )
        }

        // =============================================================
        // 2. MAIN RESULT CARD & SCORECARD
        // =============================================================
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = QuizoraOrangePrimary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
            // Trophy + Optional Celebratory Confetti
            Box(
                modifier = Modifier.size(190.dp),
                contentAlignment = Alignment.Center
            ) {
                if (state.hasConfetti) {
                    ConfettiSparklesCanvas(modifier = Modifier.fillMaxSize())
                }

                Image(
                    painter = painterResource(id = state.trophyRes),
                    contentDescription = "Achievement Trophy",
                    modifier = Modifier.size(130.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Title: "Quiz Completed!"
            Text(
                text = "Quiz Completed!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                color = QuizoraTextDark
            )

            if (state.isTimedOutSubmission) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFFF3E0),
                    border = BorderStroke(1.dp, Color(0xFFFF9F1C).copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Time limit reached • Score recorded automatically",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE65100),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Score Ratio (e.g. "8 / 10")
            Text(
                text = "${state.score} / ${state.maxScore}",
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                color = QuizoraTextDark,
                letterSpacing = (-1).sp
            )

            // Score Percentage (e.g. "80%")
            Text(
                text = "${state.percentage}%",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                color = QuizoraTextDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Remark (e.g., "Excellinte ka!", "Very Good", "Good", "Average", "Passed", "Failed")
            Text(
                text = state.remark,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                color = if (state.remark == "Failed") Color(0xFFD32F2F) else QuizoraTextDark
            )

            Spacer(modifier = Modifier.height(34.dp))

            // =============================================================
            // 3. ACTION BUTTON: "View Details" (Shows Correct/Wrong Breakdown)
            // =============================================================
            Surface(
                onClick = { resultViewModel.showDetailsSheet(true) },
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFEFE8DE)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "View Details",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = QuizoraTextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // =============================================================
            // 4. ACTION BUTTON: "Back to Home" (Obsidian Black Pill)
            // =============================================================
            Button(
                onClick = {
                    if (isTeacher) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E1E1E)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = if (isTeacher) "Back to Results" else "Back to Home",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.White
                )
            }
        }
        }
    }

    // =============================================================
    // 5. VIEW DETAILS BOTTOM SHEET (Correct vs Wrong Answer Breakdown)
    // =============================================================
    if (state.isDetailsSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { resultViewModel.showDetailsSheet(false) },
            containerColor = Color(0xFFFFFDF9),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "${state.quizTitle} Breakdown",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = QuizoraTextDark
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Summary Pills: Correct vs Wrong
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Correct Badge
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFE8F5E9),
                        border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Correct",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${state.correctCount} Correct",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }

                    // Wrong Badge
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFEBEE),
                        border = BorderStroke(1.dp, Color(0xFFFFCDD2)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = "Wrong",
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${state.wrongCount} Wrong",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Questions Breakdown List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    if (state.answerDetails.isEmpty()) {
                        item {
                            Text(
                                text = "You answered ${state.correctCount} out of ${state.maxScore} questions correctly.",
                                fontSize = 14.sp,
                                color = Color(0xFF757575),
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        itemsIndexed(state.answerDetails) { index, detail ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, if (detail.isCorrect) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)),
                                shadowElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(
                                                imageVector = if (detail.isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                                contentDescription = if (detail.isCorrect) "Correct" else "Wrong",
                                                tint = if (detail.isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828),
                                                modifier = Modifier.size(20.dp).padding(top = 2.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "${index + 1}. ${detail.questionText}",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = QuizoraTextDark
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (detail.isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                        ) {
                                            Text(
                                                text = if (detail.isCorrect) "+1 pt" else "0 pt",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (detail.isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    // Display choice details if available
                                    if (detail.chosenChoiceText != null || detail.correctChoiceText != null) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 30.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            if (!detail.isCorrect && detail.chosenChoiceText != null) {
                                                Text(
                                                    text = "Your answer: ${detail.chosenChoiceText}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color(0xFFC62828)
                                                )
                                            }
                                            if (detail.correctChoiceText != null) {
                                                Text(
                                                    text = "Correct answer: ${detail.correctChoiceText}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color(0xFF2E7D32)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Celebratory Confetti & Sparkles Canvas
// -------------------------------------------------------------
@Composable
private fun ConfettiSparklesCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Orange 4-pointed stars
        drawStar(center = Offset(w * 0.18f, h * 0.32f), radius = 10f, color = Color(0xFFFF9F1C))
        drawStar(center = Offset(w * 0.82f, h * 0.30f), radius = 10f, color = Color(0xFFFF9F1C))
        drawStar(center = Offset(w * 0.22f, h * 0.70f), radius = 8f, color = Color(0xFFFF9F1C))
        drawStar(center = Offset(w * 0.82f, h * 0.68f), radius = 9f, color = Color(0xFFFF9F1C))

        // 2. Teal / Cyan Diamonds
        drawDiamond(center = Offset(w * 0.70f, h * 0.36f), radius = 9f, color = Color(0xFF4DB6AC))
        drawDiamond(center = Offset(w * 0.20f, h * 0.62f), radius = 7f, color = Color(0xFF4FC3F7))
        drawDiamond(center = Offset(w * 0.84f, h * 0.58f), radius = 8f, color = Color(0xFF4DB6AC))

        // 3. Gold & Green Sparkle Dots
        drawCircle(color = Color(0xFFFFCA28), radius = 5f, center = Offset(w * 0.32f, h * 0.38f))
        drawCircle(color = Color(0xFFFFCA28), radius = 4f, center = Offset(w * 0.20f, h * 0.44f))
        drawCircle(color = Color(0xFFFFCA28), radius = 4.5f, center = Offset(w * 0.83f, h * 0.44f))
        drawCircle(color = Color(0xFF81C784), radius = 5f, center = Offset(w * 0.84f, h * 0.48f))
        drawCircle(color = Color(0xFF81C784), radius = 4f, center = Offset(w * 0.18f, h * 0.50f))

        // 4. Floating Confetti Ribbons
        drawCircle(color = Color(0xFF64B5F6), radius = 6f, center = Offset(w * 0.26f, h * 0.24f))
        drawCircle(color = Color(0xFF64B5F6), radius = 5f, center = Offset(w * 0.75f, h * 0.24f))
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius * 1.3f)
        cubicTo(center.x, center.y, center.x, center.y, center.x + radius * 1.3f, center.y)
        cubicTo(center.x, center.y, center.x, center.y, center.x, center.y + radius * 1.3f)
        cubicTo(center.x, center.y, center.x, center.y, center.x - radius * 1.3f, center.y)
        close()
    }
    drawPath(path = path, color = color)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDiamond(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius, center.y)
        close()
    }
    drawPath(path = path, color = color)
}
