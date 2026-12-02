package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.QuizoraCardWhite
import com.example.quizora.ui.theme.QuizoraOrangePrimary
import com.example.quizora.ui.theme.QuizoraTextDark
import com.example.quizora.ui.theme.QuizoraTextGray
import com.example.quizora.ui.viewmodel.QuizTakingViewModel
import kotlinx.coroutines.delay

@Composable
fun QuizTakingScreen(
    attemptId: Int,
    navController: NavController,
    quizTakingViewModel: QuizTakingViewModel = viewModel()
) {
    val state = quizTakingViewModel.uiState

    LaunchedEffect(attemptId) {
        quizTakingViewModel.initialize(attemptId)
    }

    LaunchedEffect(state.autoSubmittedAttemptId) {
        val submittedId = state.autoSubmittedAttemptId
        if (submittedId != null) {
            delay(1800L)
            navController.navigate(Screen.Result.createRoute(submittedId)) {
                popUpTo(Screen.Home.route)
            }
        }
    }

    val currentQuestion = state.currentQuestion

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFF9F1C))
    ) {
        // =============================================================
        // 1. TOP ORANGE HEADER (Status Bar + Counter & Timer)
        // =============================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Question Progress Counter (e.g. "1 / 10")
                Text(
                    text = state.questionCounterText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = QuizoraTextDark
                )

                // Timer Display (scoped composable avoids recomposing entire screen each second)
                QuizTimerBadge(remainingSecondsProvider = { quizTakingViewModel.remainingSeconds })
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // =============================================================
        // 2. MAIN WHITE QUESTION CONTAINER (Rounded Top Sheet)
        // =============================================================
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = Color(0xFFFFFDF9)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Scrollable Question Content (Question + Choices)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        // Question Text (e.g. "What is 2 + 2?")
                        Text(
                            text = currentQuestion?.questionText ?: "Loading Question...",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = QuizoraTextDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(28.dp))
                    }

                    // Choices List with "A, B, C, D" indicators
                    if (currentQuestion != null) {
                        itemsIndexed(
                            items = currentQuestion.choices,
                            key = { _, choice -> choice.id }
                        ) { index, choice ->
                            val choiceLetter = ('A' + index).toString()
                            val isSelected = state.selectedAnswers[currentQuestion.id] == choice.id

                            QuizChoicePill(
                                choiceLetter = choiceLetter,
                                choiceText = choice.choiceText,
                                isSelected = isSelected,
                                onClick = {
                                    quizTakingViewModel.selectChoice(currentQuestion.id, choice.id)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // =============================================================
                // 3. BOTTOM BUTTON: "Next Question" or "Submit Quiz"
                // =============================================================
                Button(
                    onClick = {
                        quizTakingViewModel.onNextOrSubmit { submittedAttemptId ->
                            navController.navigate(Screen.Result.createRoute(submittedAttemptId)) {
                                popUpTo(Screen.Home.route)
                            }
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E1E1E)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = !state.isSubmitting && !state.isTimedOut
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = if (state.isLastQuestion) "Submit Quiz" else "Next Question",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    if (state.isTimedOut) {
        val totalCount = state.questions.size
        AlertDialog(
            onDismissRequest = { /* Mandatory auto-submission on time limit */ },
            containerColor = QuizoraCardWhite,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Time's Up!",
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "The time limit for this quiz has expired.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = QuizoraTextDark
                    )
                    Text(
                        text = "Your answered questions (${state.answeredCount}/$totalCount) have been automatically submitted and recorded.",
                        fontSize = 13.sp,
                        color = QuizoraTextGray
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val submittedId = state.autoSubmittedAttemptId
                        if (submittedId != null) {
                            navController.navigate(Screen.Result.createRoute(submittedId)) {
                                popUpTo(Screen.Home.route)
                            }
                        }
                    },
                    enabled = state.autoSubmittedAttemptId != null,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
                ) {
                    if (state.autoSubmittedAttemptId == null) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("View Result", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        )
    }
}

// -------------------------------------------------------------
// Component: Quiz Choice Pill (A, B, C, D with Radio Button)
// -------------------------------------------------------------
@Composable
private fun QuizTimerBadge(remainingSecondsProvider: () -> Int) {
    val totalSeconds = remainingSecondsProvider().coerceAtLeast(0)
    val formatted = String.format(
        java.util.Locale.US,
        "%02d:%02d",
        totalSeconds / 60,
        totalSeconds % 60
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Outlined.Timer,
            contentDescription = "Timer",
            tint = QuizoraTextDark,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = formatted,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            color = QuizoraTextDark
        )
    }
}

@Composable
private fun QuizChoicePill(
    choiceLetter: String,
    choiceText: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        color = if (isSelected) Color(0xFFFFF8EE) else Color.White,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) Color(0xFFFF9F1C) else Color(0xFFEFE8DE)
        ),
        shadowElevation = if (isSelected) 2.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Radio Indicator (Filled Orange with White Dot when selected)
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(Color(0xFFFF9F1C), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color.White, CircleShape)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .border(2.dp, Color(0xFFD0C8BE), CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Choice Letter & Option Text (e.g. "A.  3" or "B.  4")
            Text(
                text = "$choiceLetter.  $choiceText",
                fontSize = 17.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                fontFamily = FontFamily.SansSerif,
                color = QuizoraTextDark
            )
        }
    }
}
