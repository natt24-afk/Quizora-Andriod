package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.quizora.data.models.QuestionDetailResponse
import com.example.quizora.ui.components.TeacherTopHeader
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.*
import com.example.quizora.ui.viewmodel.TeacherQuestionViewModel

@Composable
fun ManageQuestionsScreen(
    quizId: Int?,
    navController: NavController,
    viewModel: TeacherQuestionViewModel = viewModel()
) {
    val state = viewModel.uiState
    var quizDropdownExpanded by remember { mutableStateOf(false) }
    var questionPendingDelete by remember { mutableStateOf<QuestionDetailResponse?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.initializeForManage(quizId)
    }

    LaunchedEffect(state.actionSuccessMessage, state.errorMessage) {
        val msg = state.actionSuccessMessage ?: state.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = QuizoraBackground,
        bottomBar = {
            Surface(
                color = QuizoraBackground,
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    val activeQuizId = state.selectedQuizId
                    if (activeQuizId != null) {
                        Button(
                            onClick = {
                                navController.navigate(
                                    Screen.TeacherAddEditQuestion.createRoute(
                                        quizId = activeQuizId,
                                        questionId = null
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add Question",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    } else if (!state.isLoading && state.quizzes.isEmpty()) {
                        Button(
                            onClick = { navController.navigate(Screen.CreateEditQuiz.createRoute(null)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
                        ) {
                            Text(
                                text = "Create a Quiz First",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            TeacherTopHeader(onBack = { navController.popBackStack() })

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Manage Questions",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = QuizoraTextDark
                )
                Text(
                    text = "Add and organize questions",
                    fontSize = 13.sp,
                    color = QuizoraTextGray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quiz Selector Dropdown (Always shows current quiz; lets teacher switch easily)
            if (state.quizzes.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { quizDropdownExpanded = true },
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFF5E6),
                        border = BorderStroke(1.dp, Color(0xFFFFE0B2))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Quiz,
                                contentDescription = null,
                                tint = QuizoraOrangeDark,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Quiz",
                                    fontSize = 11.sp,
                                    color = QuizoraTextGray,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = state.selectedQuizTitle.ifBlank { "Select a Quiz" },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuizoraTextDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Switch Quiz",
                                tint = QuizoraTextDark
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = quizDropdownExpanded,
                        onDismissRequest = { quizDropdownExpanded = false },
                        containerColor = QuizoraCardWhite
                    ) {
                        state.quizzes.forEach { quiz ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = quiz.title,
                                        fontWeight = if (quiz.id == state.selectedQuizId) FontWeight.Bold else FontWeight.Normal,
                                        color = if (quiz.id == state.selectedQuizId) QuizoraOrangeDark else QuizoraTextDark
                                    )
                                },
                                onClick = {
                                    quizDropdownExpanded = false
                                    viewModel.selectQuiz(quiz.id)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Search Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(26.dp),
                color = QuizoraCardWhite,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, Color(0xFFF0E5D8))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xFF9E9E9E),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextField(
                        value = state.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = "Search questions...",
                                color = Color(0xFF9E9E9E),
                                fontSize = 14.sp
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
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = QuizoraTextGray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Questions List
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = QuizoraOrangePrimary)
                }
            } else if (state.filteredQuestions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (state.allQuestions.isEmpty()) "No questions yet" else "No matching questions",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuizoraTextDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (state.allQuestions.isEmpty()) {
                                "Tap 'Add Question' below to create the first question for this quiz."
                            } else {
                                "Try a different search keyword."
                            },
                            fontSize = 13.sp,
                            color = QuizoraTextGray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(
                        items = state.filteredQuestions,
                        key = { _, item -> item.id }
                    ) { index, question ->
                        TeacherQuestionCard(
                            index = index,
                            question = question,
                            onEditClick = {
                                val targetQuizId = state.selectedQuizId ?: question.quizId
                                navController.navigate(
                                    Screen.TeacherAddEditQuestion.createRoute(
                                        quizId = targetQuizId,
                                        questionId = question.id
                                    )
                                )
                            },
                            onDeleteClick = {
                                questionPendingDelete = question
                            }
                        )
                    }
                }
            }
        }
    }

    val targetDelete = questionPendingDelete
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { questionPendingDelete = null },
            containerColor = QuizoraCardWhite,
            title = {
                Text("Delete Question?", fontWeight = FontWeight.Bold, color = QuizoraTextDark)
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${targetDelete.questionText}\"?",
                    color = QuizoraTextGray,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteQuestion(targetDelete.id)
                        questionPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = QuizoraErrorRed),
                    shape = CircleShape
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { questionPendingDelete = null }) {
                    Text("Cancel", color = QuizoraTextDark)
                }
            }
        )
    }
}

@Composable
private fun TeacherQuestionCard(
    index: Int,
    question: QuestionDetailResponse,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val typeLabel = when (question.questionType.lowercase()) {
        "true_false" -> "True / False"
        else -> "Multiple Choice"
    }
    val pointsText = if (question.points % 1f == 0f) {
        "${question.points.toInt()} pt${if (question.points.toInt() == 1) "" else "s"}"
    } else {
        "${question.points} pts"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEditClick),
        shape = RoundedCornerShape(18.dp),
        color = QuizoraCardWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFF3EAE0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.gold_trophy_icon),
                    contentDescription = "Question",
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${index + 1}. ${question.questionText}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "$typeLabel • $pointsText • ${question.choices.size} choices",
                    fontSize = 12.sp,
                    color = QuizoraTextGray,
                    fontWeight = FontWeight.Medium
                )
            }

            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Question",
                    tint = QuizoraTextDark,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Question",
                    tint = QuizoraErrorRed,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
