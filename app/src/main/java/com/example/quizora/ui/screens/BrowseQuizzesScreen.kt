package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.R
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.ui.navigation.QuizoraBottomNavBar
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.QuizoraCardWhite
import com.example.quizora.ui.theme.QuizoraOrangePrimary
import com.example.quizora.ui.theme.QuizoraTextDark
import com.example.quizora.ui.theme.QuizoraTextGray
import com.example.quizora.ui.viewmodel.BrowseViewModel

@Composable
fun BrowseQuizzesScreen(
    navController: NavController,
    browseViewModel: BrowseViewModel = viewModel()
) {
    val state = browseViewModel.uiState

    Scaffold(
        bottomBar = {
            QuizoraBottomNavBar(navController = navController, currentRoute = Screen.BrowseQuizzes.route)
        },
        containerColor = Color(0xFFFFFDF9)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            // =============================================================
            // 1. TOP ORANGE HEADER (Clean Horizontal Straight Line & No Right Icon)
            // =============================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFF9F1C))
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quizzes",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = QuizoraTextDark,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // =============================================================
            // 2. SEARCH BAR (Rounded Pill Card)
            // =============================================================
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                shape = RoundedCornerShape(26.dp),
                color = QuizoraCardWhite,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, Color(0xFFF0E5D8))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xFF9E9E9E),
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    TextField(
                        value = state.searchQuery,
                        onValueChange = { browseViewModel.onSearchQueryChange(it) },
                        placeholder = {
                            Text(
                                text = "Search quizzes...",
                                color = Color(0xFF9E9E9E),
                                fontSize = 15.sp
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = QuizoraOrangePrimary
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    if (state.searchQuery.isNotBlank()) {
                        IconButton(onClick = { browseViewModel.onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = Color(0xFF9E9E9E),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // =============================================================
            // 3. HORIZONTALLY SCROLLABLE CATEGORY CHIPS
            // =============================================================
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.categories) { category ->
                    val isSelected = state.selectedCategoryId == category.id
                    CategoryChip(
                        name = category.name,
                        isSelected = isSelected,
                        onClick = { browseViewModel.onCategorySelect(category.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // =============================================================
            // 4. VERTICALLY SCROLLABLE QUIZ SUBJECT CARDS (No Star Rating)
            // =============================================================
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                if (state.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = QuizoraOrangePrimary)
                        }
                    }
                } else if (state.quizzes.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No quizzes found.",
                                color = QuizoraTextGray,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    items(state.quizzes) { quiz ->
                        BrowseQuizCard(
                            quiz = quiz,
                            onStartQuiz = {
                                navController.navigate(Screen.QuizAttempt.createRoute(quiz.id))
                            }
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Component: Horizontally Scrollable Category Filter Chip
// -------------------------------------------------------------
@Composable
private fun CategoryChip(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) QuizoraOrangePrimary else QuizoraCardWhite,
        shadowElevation = if (isSelected) 3.dp else 1.dp,
        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Text(
            text = name,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (isSelected) Color.White else QuizoraTextDark,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
        )
    }
}

// -------------------------------------------------------------
// Component: Quiz Card (No Star Rating as requested)
// -------------------------------------------------------------
@Composable
private fun BrowseQuizCard(
    quiz: QuizResponse,
    onStartQuiz: () -> Unit
) {
    // Dynamically choose icon and question count based on quiz title
    val (iconRes, questionCount, timeLimit) = when {
        quiz.title.contains("Science", ignoreCase = true) -> {
            Triple(R.drawable.science_icon, 15, quiz.timeLimitMinutes.coerceAtLeast(15))
        }
        quiz.title.contains("General", ignoreCase = true) -> {
            Triple(R.drawable.general_knowledge_icon, 20, quiz.timeLimitMinutes.coerceAtLeast(15))
        }
        else -> {
            Triple(R.drawable.math_icon, 10, quiz.timeLimitMinutes.coerceAtLeast(10))
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = QuizoraCardWhite,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color(0xFFF3EAE0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Subject Icon
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = quiz.title,
                modifier = Modifier.size(56.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            // Quiz Details (Title & Question count • Time limit) - NO Star Rating
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = quiz.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "$questionCount Questions • $timeLimit min",
                    fontSize = 13.sp,
                    color = QuizoraTextGray,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Orange "Start" Button
            Button(
                onClick = onStartQuiz,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = QuizoraOrangePrimary
                ),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 8.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text(
                    text = "Start",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
