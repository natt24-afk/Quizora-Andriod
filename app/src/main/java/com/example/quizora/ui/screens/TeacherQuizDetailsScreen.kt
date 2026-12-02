package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.ui.components.QuizStatusBadge
import com.example.quizora.ui.components.TeacherTopHeader
import com.example.quizora.ui.components.subjectIconForQuiz
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.*
import com.example.quizora.ui.viewmodel.TeacherQuizViewModel

@Composable
fun TeacherQuizDetailsScreen(
    quizId: Int,
    navController: NavController,
    viewModel: TeacherQuizViewModel = viewModel()
) {
    val state = viewModel.uiState
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Overview, 1 = Questions
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(quizId) {
        viewModel.loadQuizDetails(quizId)
    }

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) {
            viewModel.clearStatusMessages()
            navController.popBackStack()
        }
    }

    val quiz = state.selectedQuiz
    val categoryName = remember(quiz, state.categories) {
        state.categories.find { it.id == quiz?.categoryId }?.name ?: "General"
    }

    Scaffold(
        containerColor = QuizoraBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            TeacherTopHeader(onBack = { navController.popBackStack() })

            if (state.isLoading && quiz == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = QuizoraOrangePrimary)
                }
            } else if (quiz == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.errorMessage ?: "Quiz not found.",
                            color = QuizoraErrorRed,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { navController.popBackStack() },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
                        ) {
                            Text("Go Back", color = Color.White)
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    // Hero Banner Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFE0B2))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xFFFFF5E6),
                                            Color(0xFFFFE8C2)
                                        )
                                    )
                                )
                                .padding(vertical = 22.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(
                                    id = subjectIconForQuiz(quiz.title, categoryName)
                                ),
                                contentDescription = quiz.title,
                                modifier = Modifier.size(68.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = quiz.title,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = QuizoraTextDark
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "${state.selectedQuizQuestions.size} Questions • ${quiz.timeLimitMinutes} min",
                                fontSize = 14.sp,
                                color = QuizoraTextGray,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                QuizStatusBadge(isPublished = quiz.isPublished)
                                Surface(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { viewModel.toggleQuizPublish(quiz) },
                                    shape = CircleShape,
                                    color = QuizoraCardWhite,
                                    border = BorderStroke(1.dp, Color(0xFFE0D5C8))
                                ) {
                                    Text(
                                        text = if (quiz.isPublished) "Set Draft" else "Publish Now",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = QuizoraOrangeDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Overview | Questions Tab Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        DetailTabButton(
                            label = "Overview",
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.weight(1f)
                        )
                        DetailTabButton(
                            label = "Questions (${state.selectedQuizQuestions.size})",
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = Color(0xFFEDE2D6))
                    Spacer(modifier = Modifier.height(16.dp))

                    if (selectedTab == 0) {
                        // OVERVIEW TAB
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = QuizoraCardWhite,
                            border = BorderStroke(1.dp, Color(0xFFF3EAE0))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                QuizMetadataRow(
                                    icon = Icons.Default.Category,
                                    label = "Category",
                                    value = categoryName
                                )
                                QuizMetadataRow(
                                    icon = Icons.Default.Timer,
                                    label = "Time Limit",
                                    value = "${quiz.timeLimitMinutes} minutes"
                                )
                                QuizMetadataRow(
                                    icon = Icons.Default.CheckCircle,
                                    label = "Passing Score",
                                    value = "${quiz.passingScore.toInt()}%"
                                )
                                QuizMetadataRow(
                                    icon = Icons.Default.Person,
                                    label = "Visibility",
                                    value = if (quiz.isPublished) "Published to Students" else "Draft (Teacher Only)"
                                )
                                QuizMetadataRow(
                                    icon = Icons.Default.Description,
                                    label = "Description",
                                    value = quiz.description?.takeIf { it.isNotBlank() } ?: "No description added."
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Button(
                            onClick = { navController.navigate(Screen.CreateEditQuiz.createRoute(quiz.id)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Edit Quiz",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, Color(0xFFE0D5C8))
                        ) {
                            Text(
                                text = "Delete Quiz",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuizoraErrorRed
                            )
                        }
                    } else {
                        // QUESTIONS PREVIEW TAB
                        if (state.selectedQuizQuestions.isEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = QuizoraCardWhite,
                                border = BorderStroke(1.dp, Color(0xFFF3EAE0))
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "No questions in this quiz yet",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = QuizoraTextDark
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tap Manage Questions below to add questions and choices.",
                                        fontSize = 13.sp,
                                        color = QuizoraTextGray
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                state.selectedQuizQuestions.forEachIndexed { index, q ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = QuizoraCardWhite,
                                        border = BorderStroke(1.dp, Color(0xFFF3EAE0))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                modifier = Modifier.size(32.dp),
                                                shape = CircleShape,
                                                color = QuizoraOrangeSoft.copy(alpha = 0.6f)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "${index + 1}",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = QuizoraOrangeDark
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = q.questionText,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = QuizoraTextDark,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "${q.choices.size} choices • ${q.points.toInt()} pts",
                                                    fontSize = 12.sp,
                                                    color = QuizoraTextGray
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { navController.navigate(Screen.TeacherManageQuestions.createRoute(quiz.id)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
                        ) {
                            Text(
                                text = "Manage Questions",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    if (showDeleteDialog && quiz != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = QuizoraCardWhite,
            title = {
                Text("Delete Quiz?", fontWeight = FontWeight.Bold, color = QuizoraTextDark)
            },
            text = {
                Text(
                    "Delete \"${quiz.title}\" permanently? All its questions and attempt records will be removed.",
                    color = QuizoraTextGray
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteQuiz(quiz.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = QuizoraErrorRed),
                    shape = CircleShape
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = QuizoraTextDark)
                }
            }
        )
    }
}

@Composable
private fun DetailTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) QuizoraTextDark else QuizoraTextGray
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(3.dp)
                .background(
                    color = if (selected) QuizoraOrangePrimary else Color.Transparent,
                    shape = CircleShape
                )
        )
    }
}

@Composable
private fun QuizMetadataRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = QuizoraOrangePrimary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                fontSize = 12.sp,
                color = QuizoraTextGray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                fontSize = 15.sp,
                color = QuizoraTextDark,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
