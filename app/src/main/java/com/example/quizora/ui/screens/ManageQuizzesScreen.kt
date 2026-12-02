package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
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
import com.example.quizora.data.models.QuizResponse
import com.example.quizora.ui.components.QuizStatusBadge
import com.example.quizora.ui.components.TeacherTopHeader
import com.example.quizora.ui.components.subjectIconForQuiz
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.navigation.TeacherBottomNavBar
import com.example.quizora.ui.theme.*
import com.example.quizora.ui.viewmodel.QuizPublishFilter
import com.example.quizora.ui.viewmodel.TeacherQuizViewModel

@Composable
fun ManageQuizzesScreen(
    navController: NavController,
    viewModel: TeacherQuizViewModel = viewModel()
) {
    val state = viewModel.uiState
    var quizPendingDelete by remember { mutableStateOf<QuizResponse?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadCategoriesAndQuizzes()
    }

    LaunchedEffect(state.actionSuccessMessage, state.errorMessage) {
        val msg = state.actionSuccessMessage ?: state.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessages()
        }
    }

    val categoryNamesById = remember(state.categories) {
        state.categories.associate { it.id to it.name }
    }

    Scaffold(
        bottomBar = {
            TeacherBottomNavBar(
                navController = navController,
                currentRoute = Screen.TeacherManageQuizzes.route
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = QuizoraBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            TeacherTopHeader()

            // Header Title & Quick "+ Create" Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "My Quizzes",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = QuizoraTextDark
                    )
                    Text(
                        text = "Manage your created quizzes",
                        fontSize = 13.sp,
                        color = QuizoraTextGray
                    )
                }

                Button(
                    onClick = { navController.navigate(Screen.CreateEditQuiz.createRoute(null)) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "New",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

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
                                text = "Search quizzes...",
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
                                contentDescription = "Clear search",
                                tint = QuizoraTextGray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status Filter Chips: All, Published, Draft
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(QuizPublishFilter.entries, key = { it.name }) { filter ->
                    val isSelected = state.publishFilter == filter
                    Surface(
                        modifier = Modifier.clickable { viewModel.onFilterChange(filter) },
                        shape = CircleShape,
                        color = if (isSelected) QuizoraOrangePrimary else QuizoraCardWhite,
                        shadowElevation = if (isSelected) 2.dp else 1.dp,
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFEEEEEE))
                    ) {
                        Text(
                            text = filter.label,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelected) Color.White else QuizoraTextDark,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quizzes List
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = QuizoraOrangePrimary)
                }
            } else if (state.filteredQuizzes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No quizzes found",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuizoraTextDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (state.allQuizzes.isEmpty()) {
                                "Tap '+ New' above to create your first quiz."
                            } else {
                                "Try a different search keyword or status filter."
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
                    contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.filteredQuizzes,
                        key = { it.id }
                    ) { quiz ->
                        val questionCount = state.questionCounts[quiz.id] ?: 0
                        val catName = categoryNamesById[quiz.categoryId]
                        TeacherQuizCard(
                            quiz = quiz,
                            questionCount = questionCount,
                            categoryName = catName,
                            onCardClick = {
                                navController.navigate(Screen.TeacherQuizDetails.createRoute(quiz.id))
                            },
                            onEditClick = {
                                navController.navigate(Screen.CreateEditQuiz.createRoute(quiz.id))
                            },
                            onManageQuestionsClick = {
                                navController.navigate(Screen.TeacherManageQuestions.createRoute(quiz.id))
                            },
                            onTogglePublishClick = {
                                viewModel.toggleQuizPublish(quiz)
                            },
                            onDeleteClick = {
                                quizPendingDelete = quiz
                            }
                        )
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    val targetDelete = quizPendingDelete
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { quizPendingDelete = null },
            containerColor = QuizoraCardWhite,
            title = {
                Text(
                    text = "Delete Quiz?",
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to permanently delete \"${targetDelete.title}\" and all its questions? This cannot be undone.",
                    color = QuizoraTextGray,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteQuiz(targetDelete.id)
                        quizPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = QuizoraErrorRed),
                    shape = CircleShape
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { quizPendingDelete = null }) {
                    Text("Cancel", color = QuizoraTextDark)
                }
            }
        )
    }
}

@Composable
private fun TeacherQuizCard(
    quiz: QuizResponse,
    questionCount: Int,
    categoryName: String?,
    onCardClick: () -> Unit,
    onEditClick: () -> Unit,
    onManageQuestionsClick: () -> Unit,
    onTogglePublishClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val iconRes = subjectIconForQuiz(quiz.title, categoryName)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(20.dp),
        color = QuizoraCardWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFF3EAE0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = quiz.title,
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quiz.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "$questionCount Questions • ${quiz.timeLimitMinutes} min",
                    fontSize = 12.sp,
                    color = QuizoraTextGray,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            QuizStatusBadge(isPublished = quiz.isPublished)

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Quiz Options",
                        tint = QuizoraTextDark
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = QuizoraCardWhite
                ) {
                    DropdownMenuItem(
                        text = { Text("View Details") },
                        onClick = {
                            menuExpanded = false
                            onCardClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Edit Quiz") },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onEditClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Manage Questions") },
                        onClick = {
                            menuExpanded = false
                            onManageQuestionsClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (quiz.isPublished) "Move to Draft" else "Publish Quiz") },
                        onClick = {
                            menuExpanded = false
                            onTogglePublishClick()
                        }
                    )
                    HorizontalDivider(color = Color(0xFFF3EAE0))
                    DropdownMenuItem(
                        text = { Text("Delete Quiz", color = QuizoraErrorRed) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = QuizoraErrorRed,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDeleteClick()
                        }
                    )
                }
            }
        }
    }
}
