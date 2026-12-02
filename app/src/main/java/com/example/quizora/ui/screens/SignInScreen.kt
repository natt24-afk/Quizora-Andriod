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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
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
fun SignInScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val uiState = authViewModel.uiState
    val focusManager = LocalFocusManager.current

    val navigateBackToWelcome: () -> Unit = {
        if (!navController.popBackStack(Screen.Welcome.route, inclusive = false)) {
            navController.navigate(Screen.Welcome.route) {
                popUpTo(Screen.SignIn.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    BackHandler(onBack = navigateBackToWelcome)

    // Navigate automatically once login succeeds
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
            .background(Color(0xFFFF9F1C)) // Rich warm orange background
    ) {
        // -------------------------------------------------------------
        // 1. TOP HEADER DECORATIVE BLOBS
        // -------------------------------------------------------------
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.TopCenter)
        ) {
            // Soft top-right corner blob
            val topRightBlob = Path().apply {
                moveTo(size.width * 0.72f, 0f)
                cubicTo(
                    size.width * 0.68f, size.height * 0.25f,
                    size.width * 0.85f, size.height * 0.42f,
                    size.width, size.height * 0.34f
                )
                lineTo(size.width, 0f)
                close()
            }
            drawPath(path = topRightBlob, color = QuizoraOrangeDark.copy(alpha = 0.22f))

            // Soft mid-left wave blob
            val midLeftBlob = Path().apply {
                moveTo(0f, size.height * 0.46f)
                cubicTo(
                    size.width * 0.26f, size.height * 0.38f,
                    size.width * 0.42f, size.height * 0.70f,
                    size.width, size.height * 0.25f
                )
                lineTo(0f, size.height)
                close()
            }
            drawPath(path = midLeftBlob, color = QuizoraOrangeLight.copy(alpha = 0.45f))
        }

        // -------------------------------------------------------------
        // 2. MAIN LAYOUT
        // -------------------------------------------------------------
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            // Top Bar: Back Arrow (Left) + Small Quizora Logo with Name (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 24.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = navigateBackToWelcome) {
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

            // Hero Header: "Sign in" + Burst Rays + Subtitle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Sign in",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        color = QuizoraTextDark,
                        letterSpacing = 0.5.sp
                    )

                    // Two burst dashes on upper-right of "Sign in"
                    Canvas(
                        modifier = Modifier
                            .size(28.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 34.dp, y = (-2).dp)
                    ) {
                        drawLine(
                            color = Color(0xFFFFE0B2).copy(alpha = 0.95f),
                            start = Offset(size.width * 0.1f, size.height * 0.55f),
                            end = Offset(size.width * 0.55f, size.height * 0.1f),
                            strokeWidth = 10f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0xFFFFE0B2).copy(alpha = 0.95f),
                            start = Offset(size.width * 0.25f, size.height * 0.85f),
                            end = Offset(size.width * 0.9f, size.height * 0.65f),
                            strokeWidth = 10f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Ready to challenge your mind?",
                    fontSize = 15.sp,
                    color = QuizoraTextDark,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // -------------------------------------------------------------
            // 3. BOTTOM CREAM SHEET WITH BALANCED AESTHETIC PROPORTIONS
            // -------------------------------------------------------------
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
                color = QuizoraBackground,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Username Soft Pill Input
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        color = Color(0xFFFAF4EB),
                        border = BorderStroke(1.dp, Color(0xFFF3E6D3)),
                        shadowElevation = 1.dp
                    ) {
                        TextField(
                            value = username,
                            onValueChange = {
                                username = it
                                if (uiState.errorMessage != null) authViewModel.clearError()
                            },
                            placeholder = {
                                Text(
                                    text = "Username",
                                    color = QuizoraTextGray,
                                    fontSize = 15.sp
                                )
                            },
                            leadingIcon = {
                                Image(
                                    painter = painterResource(id = R.drawable.username_icon),
                                    contentDescription = "Username Icon",
                                    modifier = Modifier
                                        .padding(start = 12.dp)
                                        .size(20.dp),
                                    contentScale = ContentScale.Fit
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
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
                                .defaultMinSize(minHeight = 56.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Soft Pill Input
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
                                if (uiState.errorMessage != null) authViewModel.clearError()
                            },
                            placeholder = {
                                Text(
                                    text = "Password",
                                    color = QuizoraTextGray,
                                    fontSize = 15.sp
                                )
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
                                    authViewModel.signIn(username, password)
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
                                .defaultMinSize(minHeight = 56.dp)
                        )
                    }

                    // Subtle "Forgot Password?" Link (Aesthetic touch)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, end = 6.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = "Forgot Password?",
                            color = QuizoraTextGray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Error Message (if any)
                    if (uiState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = uiState.errorMessage,
                            color = QuizoraErrorRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Primary Dark Pill "Sign In" Button
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            authViewModel.signIn(username, password)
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
                                text = "Sign In",
                                color = QuizoraCardWhite,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Aesthetic Footer Navigation to Sign Up
                    Row(
                        modifier = Modifier.padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Don't have an account? ",
                            color = QuizoraTextGray,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Sign Up",
                            color = Color(0xFFFF9800),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                navController.navigate(Screen.SignUp.route)
                            }
                        )
                    }
                }
            }
        }
    }
}