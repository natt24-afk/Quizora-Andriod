package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.data.models.UserResponse
import com.example.quizora.ui.components.TeacherTopHeader
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.navigation.TeacherBottomNavBar
import com.example.quizora.ui.theme.*
import com.example.quizora.ui.viewmodel.TeacherStudentsViewModel

@Composable
fun TeacherStudentsScreen(
    navController: NavController,
    viewModel: TeacherStudentsViewModel = viewModel()
) {
    val state = viewModel.uiState

    LaunchedEffect(Unit) {
        viewModel.loadStudents()
    }

    Scaffold(
        bottomBar = {
            TeacherBottomNavBar(
                navController = navController,
                currentRoute = Screen.TeacherStudents.route
            )
        },
        containerColor = QuizoraBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            TeacherTopHeader()

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Students",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = QuizoraTextDark
                )
                Text(
                    text = "Manage student accounts",
                    fontSize = 13.sp,
                    color = QuizoraTextGray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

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
                                text = "Search students...",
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

            Spacer(modifier = Modifier.height(14.dp))

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = QuizoraOrangePrimary)
                }
            } else if (state.filteredStudents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (state.allStudents.isEmpty()) "No students registered yet" else "No matching students",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuizoraTextDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (state.allStudents.isEmpty()) {
                                "Students who create Quizora accounts will appear here."
                            } else {
                                "Try searching by full name, username, or email."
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
                        items = state.filteredStudents,
                        key = { it.id }
                    ) { student ->
                        StudentRosterCard(
                            student = student,
                            onClick = {
                                navController.navigate(Screen.TeacherStudentDetails.createRoute(student.id))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentRosterCard(
    student: UserResponse,
    onClick: () -> Unit
) {
    val initial = student.fullName.trim().firstOrNull { it.isLetter() }?.uppercaseChar()?.toString() ?: "S"
    val badgeBg = if (student.isActive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    val badgeText = if (student.isActive) Color(0xFF2E7D32) else Color(0xFFC62828)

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
            Surface(
                modifier = Modifier.size(46.dp),
                shape = CircleShape,
                color = QuizoraOrangeSoft.copy(alpha = 0.65f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initial,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuizoraOrangeDark
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = student.fullName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = student.email,
                    fontSize = 13.sp,
                    color = QuizoraTextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = badgeBg
            ) {
                Text(
                    text = if (student.isActive) "Active" else "Inactive",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
