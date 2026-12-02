package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.R
import com.example.quizora.data.models.RecentActivityItem
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.navigation.TeacherBottomNavBar
import com.example.quizora.ui.theme.*
import com.example.quizora.ui.viewmodel.TeacherDashboardViewModel

@Composable
fun TeacherDashboardScreen(
    navController: NavController,
    viewModel: TeacherDashboardViewModel = viewModel()
) {
    val state = viewModel.uiState
    var showQuickMenu by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
    }

    val initialLetter = state.teacherName
        .trim()
        .firstOrNull { it.isLetter() }
        ?.uppercaseChar()
        ?.toString() ?: "T"

    val blobPath = remember { Path() }

    Scaffold(
        bottomBar = {
            TeacherBottomNavBar(
                navController = navController,
                currentRoute = Screen.TeacherDashboard.route
            )
        },
        containerColor = QuizoraBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. TOP WARM ORANGE HEADER + FLOATING 3-KPI CARD
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(235.dp)
                            .background(Color(0xFFFF9F1C))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            blobPath.reset()
                            blobPath.apply {
                                moveTo(size.width * 0.68f, 0f)
                                cubicTo(
                                    size.width * 0.64f, size.height * 0.38f,
                                    size.width * 0.86f, size.height * 0.62f,
                                    size.width, size.height * 0.45f
                                )
                                lineTo(size.width, 0f)
                                close()
                            }
                            drawPath(path = blobPath, color = QuizoraOrangeDark.copy(alpha = 0.22f))
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            // Top Bar Row: Menu, Logo, Avatar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    IconButton(onClick = { showQuickMenu = true }) {
                                        Icon(
                                            imageVector = Icons.Default.Menu,
                                            contentDescription = "Quick Menu",
                                            tint = QuizoraTextDark,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showQuickMenu,
                                        onDismissRequest = { showQuickMenu = false },
                                        containerColor = QuizoraCardWhite
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Create New Quiz") },
                                            onClick = {
                                                showQuickMenu = false
                                                navController.navigate(Screen.CreateEditQuiz.createRoute(null))
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Manage Quizzes") },
                                            onClick = {
                                                showQuickMenu = false
                                                navController.navigate(Screen.TeacherManageQuizzes.route)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("View Students") },
                                            onClick = {
                                                showQuickMenu = false
                                                navController.navigate(Screen.TeacherStudents.route)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Refresh Stats") },
                                            onClick = {
                                                showQuickMenu = false
                                                viewModel.loadDashboard()
                                            }
                                        )
                                    }
                                }

                                Image(
                                    painter = painterResource(id = R.drawable.quizora_with_name_logo),
                                    contentDescription = "Quizora Logo",
                                    modifier = Modifier.height(32.dp),
                                    contentScale = ContentScale.Fit
                                )

                                Surface(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .clickable { navController.navigate(Screen.TeacherProfile.route) },
                                    shape = CircleShape,
                                    color = Color(0xFFFFF3E0),
                                    border = BorderStroke(2.dp, Color.White)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = initialLetter,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = QuizoraOrangeDark
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Hello, ${state.teacherName}!",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = QuizoraTextDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Manage your quizzes and students",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = QuizoraTextDark.copy(alpha = 0.78f)
                            )
                        }
                    }

                    // Floating 3-KPI Summary Card overlapping orange header
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 182.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = QuizoraCardWhite,
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.dp, Color(0xFFF3EAE0))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // KPI 1: Total Quizzes
                            TeacherKpiItem(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { navController.navigate(Screen.TeacherManageQuizzes.route) },
                                icon = {
                                    Image(
                                        painter = painterResource(id = R.drawable.gold_trophy_icon),
                                        contentDescription = "Quizzes",
                                        modifier = Modifier.size(34.dp)
                                    )
                                },
                                value = "${state.totalQuizzes}",
                                label = "Quizzes"
                            )

                            VerticalDivider(
                                modifier = Modifier.height(52.dp),
                                color = Color(0xFFF0E5D8)
                            )

                            // KPI 2: Total Students
                            TeacherKpiItem(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { navController.navigate(Screen.TeacherStudents.route) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Group,
                                        contentDescription = "Students",
                                        tint = QuizoraOrangePrimary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                },
                                value = "${state.totalStudents}",
                                label = "Students"
                            )

                            VerticalDivider(
                                modifier = Modifier.height(52.dp),
                                color = Color(0xFFF0E5D8)
                            )

                            // KPI 3: Passing Rate
                            TeacherKpiItem(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { navController.navigate(Screen.TeacherStudentResults.createRoute(null)) },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.BarChart,
                                        contentDescription = "Passing Rate",
                                        tint = QuizoraOrangePrimary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                },
                                value = "${state.passingRatePercentage.toInt()}%",
                                label = "Pass Rate"
                            )
                        }
                    }
                }
            }

            // Error Banner (if server unreachable)
            if (state.errorMessage != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = QuizoraErrorRed.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, QuizoraErrorRed.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.errorMessage,
                                color = QuizoraErrorRed,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.loadDashboard() }) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Retry",
                                    tint = QuizoraErrorRed
                                )
                            }
                        }
                    }
                }
            }

            // 2. QUICK ACTIONS SECTION
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Quick Actions",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuizoraTextDark
                    )

                    Button(
                        onClick = { navController.navigate(Screen.CreateEditQuiz.createRoute(null)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Create Quiz",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = { navController.navigate(Screen.TeacherManageQuestions.createRoute(null)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFAD33)),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Manage Questions",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // 3. RECENT ACTIVITY HEADER
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Activity",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuizoraTextDark
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { navController.navigate(Screen.TeacherStudentResults.createRoute(null)) }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "View All",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = QuizoraOrangeDark
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "View All",
                            tint = QuizoraOrangeDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 4. RECENT ACTIVITY LIST
            if (state.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = QuizoraOrangePrimary)
                    }
                }
            } else if (state.recentActivity.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = QuizoraCardWhite,
                        border = BorderStroke(1.dp, Color(0xFFF3EAE0))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No student attempts yet",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = QuizoraTextDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Published quizzes taken by students will appear here in real time.",
                                fontSize = 13.sp,
                                color = QuizoraTextGray
                            )
                        }
                    }
                }
            } else {
                items(
                    items = state.recentActivity,
                    key = { it.attemptId }
                ) { activity ->
                    RecentActivityCard(
                        item = activity,
                        onClick = {
                            navController.navigate(Screen.TeacherStudentDetails.createRoute(activity.studentId))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TeacherKpiItem(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    value: String,
    label: String
) {
    Column(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        icon()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = QuizoraTextDark
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = QuizoraTextGray
        )
    }
}

@Composable
private fun RecentActivityCard(
    item: RecentActivityItem,
    onClick: () -> Unit
) {
    val initial = item.studentName.trim().firstOrNull { it.isLetter() }?.uppercaseChar()?.toString() ?: "S"
    val scoreColor = if (item.isPassed) QuizoraSuccessGreen else QuizoraErrorRed

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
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
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = QuizoraOrangeSoft.copy(alpha = 0.6f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initial,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuizoraOrangeDark
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "New attempt • ${item.quizTitle}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuizoraTextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = scoreColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "${item.percentage.toInt()}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "by ${item.studentName} • ${item.timeAgo}",
                    fontSize = 12.sp,
                    color = QuizoraTextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Details",
                tint = QuizoraTextGray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
