package com.example.quizora.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.quizora.R
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.QuizoraBackground
import com.example.quizora.ui.theme.QuizoraCardWhite
import com.example.quizora.ui.theme.QuizoraDarkButton
import com.example.quizora.ui.theme.QuizoraOrangeDark
import com.example.quizora.ui.theme.QuizoraOrangeLight
import com.example.quizora.ui.theme.QuizoraOrangePrimary
import com.example.quizora.ui.theme.QuizoraTextDark

@Composable
fun WelcomeScreen(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(QuizoraBackground)
    ) {
        // 1. TOP-RIGHT LAYERED DECORATIVE BLOBS
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .align(Alignment.TopEnd)
        ) {
            val topDarkPath = Path().apply {
                moveTo(size.width * 0.45f, 0f)
                cubicTo(
                    size.width * 0.50f, size.height * 0.65f,
                    size.width * 0.75f, size.height * 0.90f,
                    size.width, size.height * 0.50f
                )
                lineTo(size.width, 0f)
                close()
            }
            drawPath(path = topDarkPath, color = QuizoraOrangeDark)

            val topLightPath = Path().apply {
                moveTo(size.width * 0.60f, 0f)
                cubicTo(
                    size.width * 0.65f, size.height * 0.45f,
                    size.width * 0.82f, size.height * 0.70f,
                    size.width, size.height * 0.35f
                )
                lineTo(size.width, 0f)
                close()
            }
            drawPath(path = topLightPath, color = QuizoraOrangeLight)
        }

        // 2. MIDDLE-TO-BOTTOM S-WAVE & PLAYFUL DASHES
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.44f)
                .align(Alignment.BottomCenter)
        ) {
            val wavePath = Path().apply {
                moveTo(0f, size.height * 0.16f)
                cubicTo(
                    size.width * 0.22f, 0f,
                    size.width * 0.60f, size.height * 0.28f,
                    size.width, size.height * 0.05f
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(path = wavePath, color = QuizoraOrangePrimary)

            // Upper burst dash (angled up & left)
            drawLine(
                color = Color(0xFFFFE0B2),
                start = Offset(size.width * 0.17f, size.height * 0.28f),
                end = Offset(size.width * 0.11f, size.height * 0.21f),
                strokeWidth = 22f,
                cap = StrokeCap.Round
            )

            // Lower burst dash (angled outwards to the left)
            drawLine(
                color = Color(0xFFFFE0B2),
                start = Offset(size.width * 0.16f, size.height * 0.35f),
                end = Offset(size.width * 0.08f, size.height * 0.34f),
                strokeWidth = 22f,
                cap = StrokeCap.Round
            )
        }

        // 3. SCREEN CONTENT
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.9f))

            Image(
                painter = painterResource(id = R.drawable.quizora_playful_quiz_sparkle_logo),
                contentDescription = "Quizora Logo",
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .height(275.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.weight(0.25f))

            Text(
                text = "WELCOME!",
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                color = QuizoraTextDark,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Challenge your mind,\ndiscover new things!",
                fontSize = 14.sp,
                color = QuizoraTextDark.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                letterSpacing = 0.3.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.weight(0.4f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 46.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { navController.navigate(Screen.SignIn.route) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = QuizoraDarkButton
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = "Sign In",
                        color = QuizoraCardWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { navController.navigate(Screen.SignUp.route) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = QuizoraCardWhite
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        text = "Sign Up",
                        color = QuizoraDarkButton,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}