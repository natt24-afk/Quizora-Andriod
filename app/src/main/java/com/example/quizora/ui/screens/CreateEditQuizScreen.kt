package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.ui.components.QuizStatusBadge
import com.example.quizora.ui.components.TeacherTopHeader
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.*
import com.example.quizora.ui.viewmodel.TeacherQuizViewModel

@Composable
fun CreateEditQuizScreen(
    quizId: Int?,
    navController: NavController,
    viewModel: TeacherQuizViewModel = viewModel()
) {
    val isEditMode = quizId != null
    val state = viewModel.uiState

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    var timeLimitText by remember { mutableStateOf("15") }
    var passingScoreText by remember { mutableStateOf("75") }
    var isPublished by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var initializedFromServer by remember { mutableStateOf(false) }

    LaunchedEffect(quizId) {
        viewModel.clearStatusMessages()
        if (quizId != null) {
            viewModel.loadQuizDetails(quizId)
        } else {
            viewModel.loadCategoriesOnly()
        }
    }

    // Pre-populate fields when editing an existing quiz
    LaunchedEffect(state.selectedQuiz, state.categories) {
        if (isEditMode && state.selectedQuiz != null && !initializedFromServer) {
            val q = state.selectedQuiz
            title = q.title
            description = q.description ?: ""
            selectedCategoryId = q.categoryId
            timeLimitText = q.timeLimitMinutes.toString()
            passingScoreText = q.passingScore.toInt().toString()
            isPublished = q.isPublished
            initializedFromServer = true
        } else if (!isEditMode && selectedCategoryId == null && state.categories.isNotEmpty()) {
            selectedCategoryId = state.categories.first().id
        }
    }

    // Navigate after successful save
    LaunchedEffect(state.savedQuizId) {
        val savedId = state.savedQuizId
        if (savedId != null) {
            viewModel.clearStatusMessages()
            if (isEditMode) {
                navController.popBackStack()
            } else {
                navController.navigate(Screen.TeacherQuizDetails.createRoute(savedId)) {
                    popUpTo(Screen.CreateEditQuiz.route) { inclusive = true }
                }
            }
        }
    }

    val selectedCategoryName = remember(selectedCategoryId, state.categories) {
        state.categories.find { it.id == selectedCategoryId }?.name ?: "Select Category"
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = QuizoraCardWhite,
        unfocusedContainerColor = QuizoraCardWhite,
        focusedBorderColor = QuizoraOrangePrimary,
        unfocusedBorderColor = Color(0xFFE8DDD0),
        cursorColor = QuizoraOrangePrimary,
        focusedTextColor = QuizoraTextDark,
        unfocusedTextColor = QuizoraTextDark
    )

    Scaffold(
        containerColor = QuizoraBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            TeacherTopHeader(onBack = { navController.popBackStack() })

            if (isEditMode && state.isLoading && !initializedFromServer) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = QuizoraOrangePrimary)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column {
                        Text(
                            text = if (isEditMode) "Edit Quiz" else "Create New Quiz",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = QuizoraTextDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isEditMode) "Update quiz information" else "Set up your quiz details",
                            fontSize = 14.sp,
                            color = QuizoraTextGray
                        )
                    }

                    // Error banner
                    val errorToShow = localError ?: state.errorMessage
                    if (errorToShow != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = QuizoraErrorRed.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, QuizoraErrorRed.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = errorToShow,
                                color = QuizoraErrorRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // 1. Quiz Title *
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Quiz Title *",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuizoraTextDark
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                                localError = null
                            },
                            placeholder = { Text("Enter quiz title...", color = QuizoraTextLightGray) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 2. Description
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Description",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuizoraTextDark
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = { Text("Enter description...", color = QuizoraTextLightGray) },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 3. Category *
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Category *",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuizoraTextDark
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { categoryDropdownExpanded = true },
                                shape = RoundedCornerShape(16.dp),
                                color = QuizoraCardWhite,
                                border = BorderStroke(1.dp, Color(0xFFE8DDD0))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Category,
                                        contentDescription = null,
                                        tint = QuizoraOrangePrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = selectedCategoryName,
                                        fontSize = 15.sp,
                                        color = if (selectedCategoryId != null) QuizoraTextDark else QuizoraTextLightGray,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Select Category",
                                        tint = QuizoraTextGray
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = categoryDropdownExpanded,
                                onDismissRequest = { categoryDropdownExpanded = false },
                                containerColor = QuizoraCardWhite
                            ) {
                                if (state.categories.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("No categories available") },
                                        onClick = { categoryDropdownExpanded = false }
                                    )
                                } else {
                                    state.categories.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat.name, fontWeight = FontWeight.Medium) },
                                            onClick = {
                                                selectedCategoryId = cat.id
                                                localError = null
                                                categoryDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Time Limit (minutes) * & Passing Score (%)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Time Limit (min) *",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuizoraTextDark
                            )
                            OutlinedTextField(
                                value = timeLimitText,
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() } && input.length <= 3) {
                                        timeLimitText = input
                                        localError = null
                                    }
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Timer,
                                        contentDescription = null,
                                        tint = QuizoraOrangePrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                placeholder = { Text("15", color = QuizoraTextLightGray) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Passing Score (%)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuizoraTextDark
                            )
                            OutlinedTextField(
                                value = passingScoreText,
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() } && input.length <= 3) {
                                        passingScoreText = input
                                        localError = null
                                    }
                                },
                                placeholder = { Text("75", color = QuizoraTextLightGray) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // 5. Publish Toggle Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = QuizoraCardWhite,
                        border = BorderStroke(1.dp, Color(0xFFE8DDD0))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Visibility",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = QuizoraTextDark
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    QuizStatusBadge(isPublished = isPublished)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isPublished) {
                                        "Students can see and take this quiz"
                                    } else {
                                        "Saved as Draft until you publish it"
                                    },
                                    fontSize = 12.sp,
                                    color = QuizoraTextGray
                                )
                            }
                            Switch(
                                checked = isPublished,
                                onCheckedChange = { isPublished = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = QuizoraOrangePrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Primary Submit Button
                    Button(
                        onClick = {
                            val trimmedTitle = title.trim()
                            val catId = selectedCategoryId
                            val timeMin = timeLimitText.toIntOrNull()
                            val passScore = passingScoreText.toFloatOrNull() ?: 75f

                            when {
                                trimmedTitle.length < 3 -> {
                                    localError = "Quiz title must be at least 3 characters."
                                }
                                catId == null -> {
                                    localError = "Please select a category."
                                }
                                timeMin == null || timeMin < 1 || timeMin > 300 -> {
                                    localError = "Time limit must be between 1 and 300 minutes."
                                }
                                passScore < 0f || passScore > 100f -> {
                                    localError = "Passing score must be between 0% and 100%."
                                }
                                else -> {
                                    if (quizId != null) {
                                        viewModel.updateQuiz(
                                            quizId = quizId,
                                            title = trimmedTitle,
                                            description = description,
                                            categoryId = catId,
                                            timeLimitMinutes = timeMin,
                                            passingScore = passScore,
                                            isPublished = isPublished
                                        )
                                    } else {
                                        viewModel.createQuiz(
                                            title = trimmedTitle,
                                            description = description,
                                            categoryId = catId,
                                            timeLimitMinutes = timeMin,
                                            passingScore = passScore,
                                            isPublished = isPublished
                                        )
                                    }
                                }
                            }
                        },
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = if (isEditMode) "Update Quiz" else "Create Quiz",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    // Cancel Button
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, Color(0xFFE0D5C8))
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuizoraTextDark
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
