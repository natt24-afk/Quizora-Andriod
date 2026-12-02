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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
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
import com.example.quizora.data.models.ChoiceCreateRequest
import com.example.quizora.ui.components.TeacherTopHeader
import com.example.quizora.ui.theme.*
import com.example.quizora.ui.viewmodel.TeacherQuestionViewModel

private data class ChoiceDraft(
    val text: String = "",
    val isCorrect: Boolean = false
)

@Composable
fun AddEditQuestionScreen(
    quizId: Int,
    questionId: Int?,
    navController: NavController,
    viewModel: TeacherQuestionViewModel = viewModel()
) {
    val isEditMode = questionId != null
    val state = viewModel.uiState

    var questionText by remember { mutableStateOf("") }
    var questionType by remember { mutableStateOf("multiple_choice") }
    var pointsText by remember { mutableStateOf("1") }
    var choices by remember {
        mutableStateOf(
            listOf(
                ChoiceDraft(text = "", isCorrect = true),
                ChoiceDraft(text = "", isCorrect = false),
                ChoiceDraft(text = "", isCorrect = false),
                ChoiceDraft(text = "", isCorrect = false)
            )
        )
    }
    var typeMenuExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var initializedFromServer by remember { mutableStateOf(false) }

    LaunchedEffect(quizId, questionId) {
        viewModel.clearStatusMessages()
        viewModel.loadQuestionForEdit(quizId = quizId, questionId = questionId)
    }

    LaunchedEffect(state.editingQuestion) {
        val editing = state.editingQuestion
        if (isEditMode && editing != null && !initializedFromServer) {
            questionText = editing.questionText
            questionType = editing.questionType
            pointsText = if (editing.points % 1f == 0f) {
                editing.points.toInt().toString()
            } else {
                editing.points.toString()
            }
            if (editing.choices.isNotEmpty()) {
                choices = editing.choices.map {
                    ChoiceDraft(text = it.choiceText, isCorrect = it.isCorrect)
                }
            }
            initializedFromServer = true
        }
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            viewModel.clearStatusMessages()
            navController.popBackStack()
        }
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
                            text = if (isEditMode) "Edit Question" else "Add New Question",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = QuizoraTextDark
                        )
                        val subtitle = if (state.selectedQuizTitle.isNotBlank()) {
                            state.selectedQuizTitle
                        } else if (isEditMode) {
                            "Update question details"
                        } else {
                            "Create a new question"
                        }
                        Text(
                            text = subtitle,
                            fontSize = 14.sp,
                            color = QuizoraTextGray
                        )
                    }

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

                    // 1. Question Text *
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Question Text *",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuizoraTextDark
                        )
                        OutlinedTextField(
                            value = questionText,
                            onValueChange = {
                                questionText = it
                                localError = null
                            },
                            placeholder = { Text("Enter your question...", color = QuizoraTextLightGray) },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 2. Question Type & Points Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Question Type Dropdown
                        Column(
                            modifier = Modifier.weight(1.4f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Question Type",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuizoraTextDark
                            )
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { typeMenuExpanded = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = QuizoraCardWhite,
                                    border = BorderStroke(1.dp, Color(0xFFE8DDD0))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (questionType == "true_false") "True / False" else "Multiple Choice",
                                            fontSize = 14.sp,
                                            color = QuizoraTextDark,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = "Question Type",
                                            tint = QuizoraTextGray
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = typeMenuExpanded,
                                    onDismissRequest = { typeMenuExpanded = false },
                                    containerColor = QuizoraCardWhite
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Multiple Choice") },
                                        onClick = {
                                            typeMenuExpanded = false
                                            if (questionType != "multiple_choice") {
                                                questionType = "multiple_choice"
                                                if (choices.size == 2 && choices[0].text == "True" && choices[1].text == "False") {
                                                    choices = listOf(
                                                        ChoiceDraft("", true),
                                                        ChoiceDraft("", false),
                                                        ChoiceDraft("", false),
                                                        ChoiceDraft("", false)
                                                    )
                                                }
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("True / False") },
                                        onClick = {
                                            typeMenuExpanded = false
                                            questionType = "true_false"
                                            if (!isEditMode || choices.size != 2) {
                                                choices = listOf(
                                                    ChoiceDraft("True", true),
                                                    ChoiceDraft("False", false)
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        // Points *
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Points *",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuizoraTextDark
                            )
                            OutlinedTextField(
                                value = pointsText,
                                onValueChange = { input ->
                                    if (input.isEmpty() || input.matches(Regex("^\\d{0,3}(\\.\\d?)?$"))) {
                                        pointsText = input
                                        localError = null
                                    }
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = QuizoraGoldTrophy,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                placeholder = { Text("1", color = QuizoraTextLightGray) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // 3. Choices Section Header + Add Choice Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Choices *",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuizoraTextDark
                            )
                            Text(
                                text = "Select the circle next to the correct answer",
                                fontSize = 12.sp,
                                color = QuizoraTextGray
                            )
                        }

                        if (choices.size < 6) {
                            Button(
                                onClick = {
                                    choices = choices + ChoiceDraft(text = "", isCorrect = false)
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB74D)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Add Choice",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Dynamic Choice Rows
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        choices.forEachIndexed { index, choice ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = if (choice.isCorrect) Color(0xFFF1F8E9) else QuizoraCardWhite,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (choice.isCorrect) QuizoraSuccessGreen else Color(0xFFE8DDD0)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = choice.isCorrect,
                                        onClick = {
                                            choices = choices.mapIndexed { i, item ->
                                                item.copy(isCorrect = i == index)
                                            }
                                            localError = null
                                        },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = QuizoraSuccessGreen,
                                            unselectedColor = QuizoraTextGray
                                        )
                                    )

                                    TextField(
                                        value = choice.text,
                                        onValueChange = { newText ->
                                            choices = choices.mapIndexed { i, item ->
                                                if (i == index) item.copy(text = newText) else item
                                            }
                                            localError = null
                                        },
                                        placeholder = {
                                            Text(
                                                text = "Choice ${'A' + index}",
                                                color = QuizoraTextLightGray,
                                                fontSize = 14.sp
                                            )
                                        },
                                        singleLine = true,
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent,
                                            cursorColor = QuizoraOrangePrimary,
                                            focusedTextColor = QuizoraTextDark,
                                            unfocusedTextColor = QuizoraTextDark
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (choices.size > 2) {
                                        IconButton(
                                            onClick = {
                                                val wasCorrect = choice.isCorrect
                                                val remaining = choices.filterIndexed { i, _ -> i != index }
                                                choices = if (wasCorrect && remaining.isNotEmpty()) {
                                                    remaining.mapIndexed { i, item ->
                                                        if (i == 0) item.copy(isCorrect = true) else item
                                                    }
                                                } else {
                                                    remaining
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove choice",
                                                tint = QuizoraTextGray,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Save Button
                    Button(
                        onClick = {
                            val trimmedQ = questionText.trim()
                            val parsedPoints = pointsText.toFloatOrNull()
                            val filledChoices = choices.filter { it.text.isNotBlank() }
                            val hasCorrectAmongFilled = filledChoices.any { it.isCorrect }

                            when {
                                trimmedQ.length < 3 -> {
                                    localError = "Question text must be at least 3 characters."
                                }
                                parsedPoints == null || parsedPoints < 0.5f || parsedPoints > 100f -> {
                                    localError = "Points must be between 0.5 and 100."
                                }
                                filledChoices.size < 2 -> {
                                    localError = "Please provide at least 2 non-empty answer choices."
                                }
                                !hasCorrectAmongFilled -> {
                                    localError = "Please mark one non-empty choice as the correct answer."
                                }
                                else -> {
                                    viewModel.saveQuestion(
                                        quizId = quizId,
                                        questionId = questionId,
                                        questionText = trimmedQ,
                                        questionType = questionType,
                                        points = parsedPoints,
                                        choices = filledChoices.map {
                                            ChoiceCreateRequest(
                                                choiceText = it.text.trim(),
                                                isCorrect = it.isCorrect
                                            )
                                        }
                                    )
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
                                text = if (isEditMode) "Update Question" else "Save Question",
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
