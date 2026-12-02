package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.R
import com.example.quizora.ui.navigation.QuizoraBottomNavBar
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.QuizoraCardWhite
import com.example.quizora.ui.theme.QuizoraOrangePrimary
import com.example.quizora.ui.theme.QuizoraTextDark
import com.example.quizora.ui.theme.QuizoraTextGray
import com.example.quizora.ui.viewmodel.HistoryItemUiModel
import com.example.quizora.ui.viewmodel.HistoryViewModel

@Composable
fun HistoryScreen(
    navController: NavController,
    historyViewModel: HistoryViewModel = viewModel()
) {
    val state = historyViewModel.uiState
    val isHistoryEmpty by remember {
        derivedStateOf { historyViewModel.uiState.historyItems.isEmpty() }
    }

    // Always fetch latest attempts when entering History Screen
    LaunchedEffect(Unit) {
        historyViewModel.loadHistory()
    }

    Scaffold(
        bottomBar = {
            QuizoraBottomNavBar(navController = navController, currentRoute = Screen.History.route)
        },
        containerColor = Color(0xFFFFFDF9)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            // =============================================================
            // 1. TOP BACKGROUND ORGANIC ORANGE ACCENT (Matching Screen 11 Image)
            // =============================================================
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                val center = Offset(size.width * 0.90f, size.height * 0.10f)
                // Outer subtle warm glow
                drawCircle(
                    color = Color(0xFFFFB347).copy(alpha = 0.35f),
                    radius = size.width * 0.52f,
                    center = center
                )
                // Inner vibrant warm orange circle
                drawCircle(
                    color = Color(0xFFFF9F1C),
                    radius = size.width * 0.38f,
                    center = center
                )
            }

            // =============================================================
            // 2. MAIN CONTENT (Header Title + History Cards / Empty State)
            // =============================================================
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                // Top Header Bar: "My Quiz History" + Quizora with Name Logo on Top Right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 20.dp, top = 16.dp, bottom = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My Quiz History",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = QuizoraTextDark,
                        letterSpacing = 0.5.sp
                    )

                    Image(
                        painter = painterResource(id = R.drawable.quizora_with_name_logo),
                        contentDescription = "Quizora Logo",
                        modifier = Modifier.height(34.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                // History List / Empty State
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
                ) {
                    if (state.isLoading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 50.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = QuizoraOrangePrimary)
                            }
                        }
                    } else if (isHistoryEmpty) {
                        // Empty State when student has not taken any quizzes yet
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 60.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.gold_trophy_icon),
                                        contentDescription = "Empty History",
                                        modifier = Modifier
                                            .size(80.dp)
                                            .padding(bottom = 16.dp),
                                        alpha = 0.55f
                                    )

                                    Text(
                                        text = "No Quiz History Yet",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = QuizoraTextDark
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "You haven't completed any quizzes yet.\nTake a quiz to see your scores and progress here!",
                                        fontSize = 14.sp,
                                        color = QuizoraTextGray,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 20.sp
                                    )

                                    Spacer(modifier = Modifier.height(24.dp))

                                    Button(
                                        onClick = { navController.navigate(Screen.BrowseQuizzes.route) },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = QuizoraOrangePrimary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp)
                                    ) {
                                        Text(
                                            text = "Explore Quizzes",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(
                            items = state.historyItems,
                            key = { it.attemptId }
                        ) { item ->
                            HistoryCard(
                                item = item,
                                onClick = {
                                    navController.navigate(Screen.Result.createRoute(item.attemptId))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Component: History Card (Matches Screen 11 Layout Exactly)
// -------------------------------------------------------------
@Composable
private fun HistoryCard(
    item: HistoryItemUiModel,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = QuizoraCardWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFF3EAE0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Gold Trophy Icon (384x384 optimized drawable)
            Image(
                painter = painterResource(id = R.drawable.gold_trophy_icon),
                contentDescription = "Trophy",
                modifier = Modifier.size(46.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            // History Details: Title, Score & Questions, Date
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Quiz Title (e.g. "Math Basics", "Science Quiz", "General Knowledge")
                Text(
                    text = item.quizTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark
                )

                Spacer(modifier = Modifier.height(3.dp))

                // Score Percentage & Score/Total (e.g. "80% • 8/10", "100% • 15/15", "70% • 7/10")
                Text(
                    text = item.scoreText,
                    fontSize = 13.sp,
                    color = QuizoraTextGray,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Date taken (e.g. "Apr 25, 2025")
                Text(
                    text = item.dateText,
                    fontSize = 12.sp,
                    color = Color(0xFF9E9E9E),
                    fontWeight = FontWeight.Normal
                )
            }

            // Trailing Chevron Right Arrow
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Details",
                tint = QuizoraTextDark,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
