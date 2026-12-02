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
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.R
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.ui.components.formatIsoDate
import com.example.quizora.ui.components.subjectIconForQuiz
import com.example.quizora.ui.navigation.QuizoraBottomNavBar
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.QuizoraCardWhite
import com.example.quizora.ui.theme.QuizoraOrangeDark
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
    val categoryNamesById = remember(state.categories) {
        state.categories.associate { it.id to it.name }
    }
    val pendingQuizzes by remember {
        derivedStateOf {
            browseViewModel.uiState.quizzes.filter {
                it.id !in browseViewModel.uiState.completedAttemptIdsByQuiz
            }
        }
    }

    LaunchedEffect(Unit) {
        browseViewModel.loadData()
    }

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
                items(state.categories, key = { it.id }) { category ->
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
                } else if (pendingQuizzes.isEmpty()) {
                    val allCompleted = state.quizzes.isNotEmpty()
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (allCompleted) {
                                    "Completed quizzes are moved to History."
                                } else {
                                    "No quizzes found."
                                },
                                color = QuizoraTextGray,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                            if (allCompleted) {
                                Spacer(modifier = Modifier.height(6.dp))
                                TextButton(onClick = { navController.navigate(Screen.History.route) }) {
                                    Text(
                                        text = "View History",
                                        color = QuizoraOrangePrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(pendingQuizzes, key = { it.id }) { quiz ->
                        BrowseQuizCard(
                            quiz = quiz,
                            categoryName = categoryNamesById[quiz.categoryId],
                            questionCount = state.questionCounts[quiz.id],
                            creatorName = state.creatorNames[quiz.creatorId],
                            isCompleted = false,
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
    categoryName: String?,
    questionCount: Int?,
    creatorName: String?,
    isCompleted: Boolean = false,
    onStartQuiz: () -> Unit
) {
    val iconRes = subjectIconForQuiz(quiz.title, categoryName, quiz.categoryId)
    val fallbackCount = when {
        quiz.title.contains("Science", ignoreCase = true) || quiz.categoryId == 10 -> 15
        quiz.title.contains("General", ignoreCase = true) || quiz.categoryId == 11 -> 20
        else -> 10
    }
    val displayCount = questionCount ?: fallbackCount
    val timeLimit = quiz.timeLimitMinutes
    val createdDate = formatIsoDate(quiz.createdAt)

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

            // Quiz Details (Title, Question count • Time limit, Teacher • Created Date)
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = quiz.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "$displayCount Questions • $timeLimit min",
                    fontSize = 13.sp,
                    color = QuizoraTextGray,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = QuizoraOrangeDark,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${creatorName ?: "Quizora Teacher"} • $createdDate",
                        fontSize = 11.5.sp,
                        color = QuizoraTextGray,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Orange "Start" or Green "Result" Button
            Button(
                onClick = onStartQuiz,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) Color(0xFFE8F5E9) else QuizoraOrangePrimary
                ),
                border = if (isCompleted) BorderStroke(1.dp, Color(0xFFC8E6C9)) else null,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text(
                    text = if (isCompleted) "Result" else "Start",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCompleted) Color(0xFF2E7D32) else Color.White
                )
            }
        }
    }
}
