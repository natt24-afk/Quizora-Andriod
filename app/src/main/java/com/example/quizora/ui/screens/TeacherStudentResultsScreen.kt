package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.R
import com.example.quizora.ui.components.TeacherTopHeader
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.*
import com.example.quizora.ui.viewmodel.StudentResultUiItem
import com.example.quizora.ui.viewmodel.TeacherStudentsViewModel

@Composable
fun TeacherStudentResultsScreen(
    studentId: Int?,
    navController: NavController,
    viewModel: TeacherStudentsViewModel = viewModel()
) {
    val state = viewModel.uiState
    var filterMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(studentId) {
        viewModel.loadResults(studentId)
    }

    val selectedQuizTitle = remember(state.selectedQuizFilterId, state.allQuizzes) {
        state.allQuizzes.find { it.id == state.selectedQuizFilterId }?.title ?: "All Quizzes"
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

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Quiz Results",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = QuizoraTextDark
                )
                Text(
                    text = if (state.selectedStudent != null) {
                        "Performance for ${state.selectedStudent.fullName}"
                    } else {
                        "View student performance"
                    },
                    fontSize = 13.sp,
                    color = QuizoraTextGray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quiz Filter Dropdown ("All Quizzes")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { filterMenuExpanded = true },
                    shape = RoundedCornerShape(16.dp),
                    color = QuizoraCardWhite,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, Color(0xFFE8DDD0))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedQuizTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = QuizoraTextDark,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Filter by Quiz",
                            tint = QuizoraTextDark
                        )
                    }
                }

                DropdownMenu(
                    expanded = filterMenuExpanded,
                    onDismissRequest = { filterMenuExpanded = false },
                    containerColor = QuizoraCardWhite
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "All Quizzes",
                                fontWeight = if (state.selectedQuizFilterId == null) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            filterMenuExpanded = false
                            viewModel.onQuizFilterChange(null)
                        }
                    )
                    state.allQuizzes.forEach { quiz ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = quiz.title,
                                    fontWeight = if (state.selectedQuizFilterId == quiz.id) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                filterMenuExpanded = false
                                viewModel.onQuizFilterChange(quiz.id)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = QuizoraOrangePrimary)
                }
            } else if (state.filteredResults.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No quiz results yet",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuizoraTextDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Completed quiz attempts will appear here with percentage breakdowns.",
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
                        items = state.filteredResults,
                        key = { it.attemptId }
                    ) { result ->
                        StudentQuizResultCard(
                            item = result,
                            showStudentName = studentId == null,
                            onClick = {
                                navController.navigate(Screen.Result.createRoute(result.attemptId))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentQuizResultCard(
    item: StudentResultUiItem,
    showStudentName: Boolean,
    onClick: () -> Unit
) {
    val pct = item.percentage.toInt().coerceIn(0, 100)
    val scoreInt = item.score.toInt()
    val maxInt = if (item.maxScore > 0f) item.maxScore.toInt() else 10
    val progressColor = if (item.isPassed) QuizoraSuccessGreen else QuizoraErrorRed

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = QuizoraCardWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFF3EAE0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.gold_trophy_icon),
                contentDescription = "Score",
                modifier = Modifier.size(40.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.quizTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = if (showStudentName) "${item.studentName} • ${item.dateLabel}" else item.dateLabel,
                    fontSize = 12.sp,
                    color = QuizoraTextGray
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$scoreInt / $maxInt ($pct%)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = progressColor
                    )
                    Text(
                        text = if (item.isPassed) "Passed" else "Failed",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = progressColor
                    )
                }

                Spacer(modifier = Modifier.height(5.dp))

                LinearProgressIndicator(
                    progress = { pct / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = progressColor,
                    trackColor = Color(0xFFF0EAE1)
                )
            }
        }
    }
}
