package com.example.quizora.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.R
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.QuizoraBackground
import com.example.quizora.ui.theme.QuizoraCardWhite
import com.example.quizora.ui.theme.QuizoraDarkButton
import com.example.quizora.ui.theme.QuizoraErrorRed
import com.example.quizora.ui.theme.QuizoraOrangeDark
import com.example.quizora.ui.theme.QuizoraOrangeLight
import com.example.quizora.ui.theme.QuizoraOrangePrimary
import com.example.quizora.ui.theme.QuizoraTextDark
import com.example.quizora.ui.theme.QuizoraTextGray
import com.example.quizora.ui.viewmodel.AuthViewModel

@Composable
fun SignUpScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {
    // Form States
    var selectedRole by remember { mutableStateOf("student") } // "student" or "teacher"
    var idNumber by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val uiState = authViewModel.uiState
    val focusManager = LocalFocusManager.current

    val navigateBackToSignIn: () -> Unit = {
        if (!navController.popBackStack(Screen.SignIn.route, inclusive = false)) {
            navController.navigate(Screen.SignIn.route) {
                popUpTo(Screen.SignUp.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    BackHandler(onBack = navigateBackToSignIn)

    // Auto-navigate to appropriate home once registered & logged in
    LaunchedEffect(uiState.loggedInRole) {
        val role = uiState.loggedInRole
        if (role != null) {
            val destination = if (role.equals("teacher", ignoreCase = true) ||
                role.equals("admin", ignoreCase = true)
            ) {
                Screen.TeacherDashboard.route
            } else {
                Screen.Home.route
            }
            authViewModel.resetLoginState()
            navController.navigate(destination) {
                popUpTo(Screen.Welcome.route) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(QuizoraBackground)
    ) {
        // -------------------------------------------------------------
        // 1. DECORATIVE WARM ORANGE BLOBS (Top-Right & Bottom-Right)
        // -------------------------------------------------------------
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.TopEnd)
        ) {
            val path = Path().apply {
                moveTo(size.width * 0.45f, 0f)
                cubicTo(
                    size.width * 0.55f, size.height * 0.55f,
                    size.width * 0.80f, size.height * 0.75f,
                    size.width, size.height * 0.45f
                )
                lineTo(size.width, 0f)
                close()
            }
            drawPath(path = path, color = QuizoraOrangeLight)
        }

        Canvas(
            modifier = Modifier
                .size(140.dp)
                .align(Alignment.BottomEnd)
        ) {
            val path = Path().apply {
                moveTo(size.width * 0.35f, size.height)
                cubicTo(
                    size.width * 0.45f, size.height * 0.45f,
                    size.width * 0.80f, size.height * 0.55f,
                    size.width, size.height * 0.35f
                )
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path = path, color = QuizoraOrangeLight)
        }

        // -------------------------------------------------------------
        // 2. MAIN SCROLLABLE FORM
        // -------------------------------------------------------------
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Back Arrow (Left) + Quizora Logo With Name (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = navigateBackToSignIn) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = QuizoraTextDark,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.quizora_with_name_logo),
                    contentDescription = "Quizora Logo",
                    modifier = Modifier.height(34.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Title & Subtitle
            Text(
                text = "Create Account",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = QuizoraTextDark,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Join Quizora today!",
                fontSize = 15.sp,
                color = QuizoraTextDark,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(20.dp))

            // -------------------------------------------------------------
            // 3. ROLE SELECTOR PILL (Student vs. Teacher)
            // -------------------------------------------------------------
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = Color(0xFFF7EFE4),
                border = BorderStroke(1.dp, Color(0xFFEEDCC6))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Student Tab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { selectedRole = "student" },
                        shape = RoundedCornerShape(26.dp),
                        color = if (selectedRole == "student") QuizoraOrangePrimary else Color.Transparent,
                        shadowElevation = if (selectedRole == "student") 2.dp else 0.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.student_i_icon),
                                contentDescription = "Student Icon",
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Student",
                                color = if (selectedRole == "student") QuizoraTextDark else QuizoraTextGray,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Teacher Tab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { selectedRole = "teacher" },
                        shape = RoundedCornerShape(26.dp),
                        color = if (selectedRole == "teacher") QuizoraOrangePrimary else Color.Transparent,
                        shadowElevation = if (selectedRole == "teacher") 2.dp else 0.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.teacher_id_icon),
                                contentDescription = "Teacher Icon",
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Teacher",
                                color = if (selectedRole == "teacher") QuizoraTextDark else QuizoraTextGray,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // -------------------------------------------------------------
            // 4. THE 5 SOFT CREAM INPUT FIELDS
            // -------------------------------------------------------------

            // 1. Student ID / Teacher ID
            InputFieldPill(
                value = idNumber,
                onValueChange = { idNumber = it },
                placeholder = if (selectedRole == "student") "Student ID" else "Teacher ID",
                leadingIconRes = if (selectedRole == "student") R.drawable.student_i_icon else R.drawable.teacher_id_icon,
                imeAction = ImeAction.Next
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Full Name
            InputFieldPill(
                value = fullName,
                onValueChange = {
                    fullName = it
                    authViewModel.clearError()
                },
                placeholder = "Full Name",
                leadingIconRes = R.drawable.username_icon,
                imeAction = ImeAction.Next
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Email Address
            InputFieldPill(
                value = email,
                onValueChange = {
                    email = it
                    authViewModel.clearError()
                },
                placeholder = "Email Address",
                leadingIconRes = R.drawable.mail_icon,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Username
            InputFieldPill(
                value = username,
                onValueChange = {
                    username = it
                    authViewModel.clearError()
                },
                placeholder = "Username",
                leadingIconRes = R.drawable.username_icon,
                imeAction = ImeAction.Next
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 5. Password with Eye Toggle
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFFFAF4EB),
                border = BorderStroke(1.dp, Color(0xFFF3E6D3)),
                shadowElevation = 1.dp
            ) {
                TextField(
                    value = password,
                    onValueChange = {
                        password = it
                        authViewModel.clearError()
                    },
                    placeholder = {
                        Text(text = "Password", color = QuizoraTextGray, fontSize = 15.sp)
                    },
                    leadingIcon = {
                        Image(
                            painter = painterResource(id = R.drawable.password_icon),
                            contentDescription = "Password Icon",
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(20.dp),
                            contentScale = ContentScale.Fit
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide Password" else "Show Password",
                                tint = QuizoraTextGray
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            authViewModel.signUp(fullName, email, username, password, selectedRole, idNumber)
                        }
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        focusedTextColor = QuizoraTextDark,
                        unfocusedTextColor = QuizoraTextDark,
                        cursorColor = QuizoraOrangePrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 54.dp)
                )
            }

            // Error Message Display
            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.errorMessage,
                    color = QuizoraErrorRed,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Primary Dark Pill "Sign Up" Button
            Button(
                onClick = {
                    focusManager.clearFocus()
                    authViewModel.signUp(fullName, email, username, password, selectedRole, idNumber)
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = QuizoraDarkButton,
                    disabledContainerColor = QuizoraDarkButton.copy(alpha = 0.7f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = QuizoraCardWhite,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Sign Up",
                        color = QuizoraCardWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer Link: Already have an account? Sign In
            Row(
                modifier = Modifier.padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already have an account? ",
                    color = QuizoraTextGray,
                    fontSize = 14.sp
                )
                Text(
                    text = "Sign In",
                    color = Color(0xFFFF9800),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

// Reusable Soft Pill Input Composable
@Composable
private fun InputFieldPill(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIconRes: Int,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFFFAF4EB),
        border = BorderStroke(1.dp, Color(0xFFF3E6D3)),
        shadowElevation = 1.dp
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(text = placeholder, color = QuizoraTextGray, fontSize = 15.sp)
            },
            leadingIcon = {
                Image(
                    painter = painterResource(id = leadingIconRes),
                    contentDescription = placeholder,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(20.dp),
                    contentScale = ContentScale.Fit
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                focusedTextColor = QuizoraTextDark,
                unfocusedTextColor = QuizoraTextDark,
                cursorColor = QuizoraOrangePrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 54.dp)
        )
    }
}