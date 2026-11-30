package com.example.quizora.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.R
import com.example.quizora.ui.navigation.QuizoraBottomNavBar
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.*
import com.example.quizora.ui.viewmodel.DashboardViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    dashboardViewModel: DashboardViewModel = viewModel()
) {
    val state = dashboardViewModel.uiState

    // Refresh dashboard stats on every return to HomeScreen (e.g. after completing a quiz)
    LaunchedEffect(Unit) {
        dashboardViewModel.loadDashboardData()
    }

    // Flame pulse scale animation for streak >= 1
    val flameScale = remember { Animatable(1f) }
    LaunchedEffect(state.streakCount) {
        if (state.streakCount > 0) {
            flameScale.animateTo(
                targetValue = 1.15f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600),
                    repeatMode = RepeatMode.Reverse
                )
            )
        } else {
            flameScale.snapTo(1f)
        }
    }

    // Compute student's first initial for the Google-style avatar (e.g. "John" -> "J")
    val initialLetter = state.studentName
        .trim()
        .firstOrNull { it.isLetter() }
        ?.uppercaseChar()
        ?.toString() ?: "S"

    Scaffold(
        bottomBar = {
            QuizoraBottomNavBar(navController = navController, currentRoute = Screen.Home.route)
        },
        containerColor = Color(0xFFFFFDF9)
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // -------------------------------------------------------------
            // 1. TOP ORANGE HEADER + FLOATING KPI CARD
            // -------------------------------------------------------------
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Top Warm Orange Area extending edge-to-edge behind the status bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(265.dp)
                            .background(Color(0xFFFF9F1C))
                    ) {
                        // Subtle curved background blobs
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val blobPath = Path().apply {
                                moveTo(size.width * 0.70f, 0f)
                                cubicTo(
                                    size.width * 0.65f, size.height * 0.35f,
                                    size.width * 0.85f, size.height * 0.55f,
                                    size.width, size.height * 0.40f
                                )
                                lineTo(size.width, 0f)
                                close()
                            }
                            drawPath(path = blobPath, color = QuizoraOrangeDark.copy(alpha = 0.22f))
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            // Top Bar: Hamburger Menu + Circular White-Border Avatar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { /* Menu */ }) {
                                    Icon(
                                        imageVector = Icons.Default.Menu,
                                        contentDescription = "Menu",
                                        tint = QuizoraTextDark,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }

                                // Circular Profile Avatar with crisp white circular border
                                Surface(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clickable { navController.navigate(Screen.Profile.route) },
                                    shape = CircleShape,
                                    color = Color(0xFFD6DBE1),
                                    border = BorderStroke(2.5.dp, Color.White),
                                    shadowElevation = 3.dp
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Profile",
                                            tint = QuizoraTextDark,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Greeting Heading
                            Text(
                                text = "Hello, ${state.studentName}!",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black,
                                color = QuizoraTextDark,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Keep learning, keep growing!",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = QuizoraTextDark
                            )
                        }
                    }

                    // Floating Stat Card (Overlaps the bottom of the orange header)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 195.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = QuizoraCardWhite,
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Stat 1: Completed Quizzes
                            StatItem(
                                iconRes = R.drawable.gold_trophy_icon,
                                value = "${state.totalQuizzesTaken}",
                                label = "Quizzes"
                            )

                            // Vertical divider
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(42.dp)
                                    .background(Color(0xFFEEEEEE))
                            )

                            // Stat 2: Average Score %
                            StatItem(
                                iconRes = R.drawable.star_icon,
                                value = "${state.averageScorePercent}%",
                                label = "Avg Score"
                            )

                            // Vertical divider
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(42.dp)
                                    .background(Color(0xFFEEEEEE))
                            )

                            // Stat 3: Streak Count with Animation & Grayed Out when 0
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val isStreakActive = state.streakCount > 0
                                Image(
                                    painter = painterResource(id = R.drawable.streak_icon),
                                    contentDescription = "Streak Icon",
                                    colorFilter = if (isStreakActive) null else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .scale(flameScale.value)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${state.streakCount}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isStreakActive) QuizoraTextDark else QuizoraTextGray
                                )
                                Text(
                                    text = "Streak",
                                    fontSize = 12.sp,
                                    color = QuizoraTextGray,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // -------------------------------------------------------------
            // 2. "AVAILABLE QUIZZES" HEADER
            // -------------------------------------------------------------
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Available Quizzes",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = QuizoraTextDark
                    )

                    Row(
                        modifier = Modifier.clickable { navController.navigate(Screen.BrowseQuizzes.route) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "See All",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF9800)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "See All",
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // -------------------------------------------------------------
            // 3. AVAILABLE QUIZ CARDS (Live from MariaDB with Subject Icons)
            // -------------------------------------------------------------
            if (state.availableQuizzes.isEmpty()) {
                item {
                    QuizCard(
                        title = "Math Basics",
                        iconRes = R.drawable.math_icon,
                        questionsCount = 10,
                        timeLimit = 10,
                        onStartQuiz = {
                            navController.navigate(Screen.QuizAttempt.createRoute(9))
                        }
                    )
                }
            } else {
                items(state.availableQuizzes) { quiz ->
                    val (icon, count, time) = when {
                        quiz.title.contains("Science", ignoreCase = true) || quiz.categoryId == 10 -> {
                            Triple(R.drawable.science_icon, 15, 15)
                        }
                        quiz.title.contains("General", ignoreCase = true) || quiz.categoryId == 11 -> {
                            Triple(R.drawable.general_knowledge_icon, 20, 15)
                        }
                        else -> {
                            Triple(R.drawable.math_icon, 10, 10)
                        }
                    }
                    QuizCard(
                        title = quiz.title,
                        iconRes = icon,
                        questionsCount = count,
                        timeLimit = time,
                        onStartQuiz = {
                            navController.navigate(Screen.QuizAttempt.createRoute(quiz.id))
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// Subcomponent: Individual Stat Item
@Composable
private fun StatItem(iconRes: Int, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            modifier = Modifier.size(34.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = QuizoraTextDark
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = QuizoraTextGray,
            fontWeight = FontWeight.Medium
        )
    }
}

// Subcomponent: Quiz Card
@Composable
private fun QuizCard(
    title: String,
    iconRes: Int,
    questionsCount: Int,
    timeLimit: Int,
    onStartQuiz: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        color = QuizoraCardWhite,
        border = BorderStroke(1.dp, Color(0xFFF3E6D3)),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dynamic Subject Icon (Math, Science, or General Knowledge)
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$questionsCount Questions • $timeLimit min",
                    fontSize = 13.sp,
                    color = QuizoraTextGray,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onStartQuiz,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9800)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = "Start Quiz",
                        color = QuizoraCardWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}