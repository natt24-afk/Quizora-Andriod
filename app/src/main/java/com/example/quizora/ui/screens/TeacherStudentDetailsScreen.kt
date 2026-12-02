package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.ui.components.TeacherTopHeader
import com.example.quizora.ui.components.formatIsoDate
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.*
import com.example.quizora.ui.viewmodel.TeacherStudentsViewModel

@Composable
fun TeacherStudentDetailsScreen(
    studentId: Int,
    navController: NavController,
    viewModel: TeacherStudentsViewModel = viewModel()
) {
    val state = viewModel.uiState
    var showManageDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(studentId) {
        viewModel.loadStudentDetails(studentId)
    }

    LaunchedEffect(state.actionSuccessMessage, state.errorMessage) {
        val msg = state.actionSuccessMessage ?: state.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val student = state.selectedStudent

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = QuizoraBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            TeacherTopHeader(onBack = { navController.popBackStack() })

            if (state.isLoading && student == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = QuizoraOrangePrimary)
                }
            } else if (student == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.errorMessage ?: "Student not found.",
                        color = QuizoraErrorRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                val initial = student.fullName.trim().firstOrNull { it.isLetter() }?.uppercaseChar()?.toString() ?: "S"

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Enlarged Student Avatar
                    Surface(
                        modifier = Modifier.size(96.dp),
                        shape = CircleShape,
                        color = QuizoraOrangeSoft,
                        border = BorderStroke(3.dp, QuizoraOrangePrimary)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initial,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = QuizoraOrangeDark
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = student.fullName,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = QuizoraTextDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = student.email,
                        fontSize = 14.sp,
                        color = QuizoraTextGray
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Metadata Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = QuizoraCardWhite,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, Color(0xFFF3EAE0))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            StudentInfoRow(
                                icon = Icons.Default.Person,
                                label = "Role",
                                value = student.role.replaceFirstChar { it.uppercaseChar() }
                            )
                            StudentInfoRow(
                                icon = Icons.Default.CheckCircle,
                                label = "Status",
                                value = if (student.isActive) "Active" else "Inactive",
                                valueColor = if (student.isActive) QuizoraSuccessGreen else QuizoraErrorRed
                            )
                            if (!student.schoolId.isNullOrBlank()) {
                                StudentInfoRow(
                                    icon = Icons.Default.Badge,
                                    label = "Student ID",
                                    value = student.schoolId
                                )
                            }
                            StudentInfoRow(
                                icon = Icons.Default.CalendarToday,
                                label = "Joined",
                                value = formatIsoDate(student.createdAt, "Active Member")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Primary CTA: View Results
                    Button(
                        onClick = {
                            navController.navigate(Screen.TeacherStudentResults.createRoute(student.id))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
                    ) {
                        Text(
                            text = "View Results",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Secondary CTA: Manage Account (Activate / Deactivate)
                    OutlinedButton(
                        onClick = { showManageDialog = true },
                        enabled = !state.isUpdating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, Color(0xFFE0D5C8))
                    ) {
                        Text(
                            text = "Manage Account",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuizoraTextDark
                        )
                    }
                }
            }
        }
    }

    if (showManageDialog && student != null) {
        val actionLabel = if (student.isActive) "Deactivate" else "Activate"
        AlertDialog(
            onDismissRequest = { showManageDialog = false },
            containerColor = QuizoraCardWhite,
            title = {
                Text(
                    text = "$actionLabel Student Account?",
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark
                )
            },
            text = {
                Text(
                    text = if (student.isActive) {
                        "Deactivating ${student.fullName} will prevent them from signing in while keeping their quiz history intact."
                    } else {
                        "Reactivating ${student.fullName} will allow them to sign in and take quizzes again."
                    },
                    color = QuizoraTextGray,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showManageDialog = false
                        viewModel.toggleStudentActive(student)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (student.isActive) QuizoraErrorRed else QuizoraSuccessGreen
                    ),
                    shape = CircleShape
                ) {
                    Text(actionLabel, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showManageDialog = false }) {
                    Text("Cancel", color = QuizoraTextDark)
                }
            }
        )
    }
}

@Composable
private fun StudentInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = QuizoraTextDark
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = QuizoraOrangePrimary,
            modifier = Modifier.size(20.dp)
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
                color = valueColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
