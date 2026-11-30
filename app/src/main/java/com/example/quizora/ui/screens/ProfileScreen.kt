package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.R
import com.example.quizora.ui.navigation.QuizoraBottomNavBar
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.theme.QuizoraCardWhite
import com.example.quizora.ui.theme.QuizoraOrangeDark
import com.example.quizora.ui.theme.QuizoraTextDark
import com.example.quizora.ui.theme.QuizoraTextGray
import com.example.quizora.ui.viewmodel.ProfileViewModel

// -------------------------------------------------------------
// Cached Paths Holder to prevent frame allocations on scroll
// -------------------------------------------------------------
private class ProfileHeaderPaths {
    var cachedWidth: Float = -1f
    var cachedHeight: Float = -1f
    val leftBlob = Path()
    val rightBlob = Path()
    val wave = Path()
}

@Composable
fun ProfileScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel = viewModel()
) {
    val state = profileViewModel.uiState
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Redirect to Sign In when logged out
    LaunchedEffect(state.isLoggedOut) {
        if (state.isLoggedOut) {
            navController.navigate(Screen.SignIn.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Scaffold(
        bottomBar = {
            QuizoraBottomNavBar(navController = navController, currentRoute = Screen.Profile.route)
        },
        containerColor = Color(0xFFFFFDF9)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // =============================================================
            // 1. TOP ORANGE HEADER + OVERLAPPING CIRCULAR AVATAR
            // =============================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                // Warm Orange Header Background with Organic Curves
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxSize()
                        .background(Color(0xFFFF9F1C))
                ) {
                    val headerPaths = remember { ProfileHeaderPaths() }

                    // Decorative Blobs + Symmetrical Curved Wave Arch (Cached to prevent scroll allocations)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (headerPaths.cachedWidth != size.width || headerPaths.cachedHeight != size.height) {
                            headerPaths.cachedWidth = size.width
                            headerPaths.cachedHeight = size.height

                            // 1. Subtle decorative top-left organic blob
                            headerPaths.leftBlob.reset()
                            headerPaths.leftBlob.apply {
                                moveTo(0f, 0f)
                                cubicTo(
                                    size.width * 0.35f, size.height * 0.05f,
                                    size.width * 0.35f, size.height * 0.35f,
                                    0f, size.height * 0.45f
                                )
                                close()
                            }

                            // 2. Subtle decorative top-right organic blob near the logo
                            headerPaths.rightBlob.reset()
                            headerPaths.rightBlob.apply {
                                moveTo(size.width * 0.70f, 0f)
                                cubicTo(
                                    size.width * 0.65f, size.height * 0.20f,
                                    size.width * 0.88f, size.height * 0.35f,
                                    size.width, size.height * 0.25f
                                )
                                lineTo(size.width, 0f)
                                close()
                            }

                            // 3. Symmetrical Curved Wave Arch
                            val sideY = size.height * 0.94f
                            val peakY = size.height - 58.dp.toPx()

                            headerPaths.wave.reset()
                            headerPaths.wave.apply {
                                moveTo(0f, sideY)
                                cubicTo(
                                    size.width * 0.20f, sideY,
                                    size.width * 0.35f, peakY,
                                    size.width * 0.50f, peakY
                                )
                                cubicTo(
                                    size.width * 0.65f, peakY,
                                    size.width * 0.80f, sideY,
                                    size.width, sideY
                                )
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                close()
                            }
                        }

                        drawPath(path = headerPaths.leftBlob, color = QuizoraOrangeDark.copy(alpha = 0.20f))
                        drawPath(path = headerPaths.rightBlob, color = QuizoraOrangeDark.copy(alpha = 0.20f))
                        drawPath(path = headerPaths.wave, color = Color(0xFFFFFDF9))
                    }

                    // Top Action Bar: Quizora with Name Logo on Top Right
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.quizora_with_name_logo),
                            contentDescription = "Quizora Logo",
                            modifier = Modifier.height(34.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                // Centered Circular Avatar (116.dp, sitting at bottom center of header)
                Surface(
                    modifier = Modifier
                        .size(116.dp)
                        .align(Alignment.BottomCenter),
                    shape = CircleShape,
                    color = Color(0xFFD6DBE1),
                    border = BorderStroke(4.dp, Color.White),
                    shadowElevation = 5.dp
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile Avatar",
                            tint = Color(0xFF1E1E1E),
                            modifier = Modifier.size(72.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // =============================================================
            // 2. USER DETAILS: FULL NAME, EMAIL, STUDENT ID PILL
            // =============================================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Name
                Text(
                    text = state.fullName.ifBlank { "Student" },
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Email
                Text(
                    text = state.email.ifBlank { "student@example.com" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = QuizoraTextGray
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Student ID Pill Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFFFE0B2).copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "Student ID: ${state.schoolId}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuizoraTextDark,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // =============================================================
            // 3. ACTION / MENU CARD
            // =============================================================
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                color = QuizoraCardWhite,
                border = BorderStroke(1.dp, Color(0xFFF3EAE0)),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    // Item 1: My Results
                    ProfileMenuItem(
                        icon = Icons.Outlined.BarChart,
                        title = "My Results",
                        titleColor = QuizoraTextDark,
                        onClick = { navController.navigate(Screen.History.route) }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Color(0xFFF5F5F5),
                        thickness = 1.dp
                    )

                    // Item 2: Settings
                    ProfileMenuItem(
                        icon = Icons.Outlined.Settings,
                        title = "Settings",
                        titleColor = QuizoraTextDark,
                        onClick = { /* Settings action */ }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Color(0xFFF5F5F5),
                        thickness = 1.dp
                    )

                    // Item 3: Help & Support
                    ProfileMenuItem(
                        icon = Icons.Outlined.HelpOutline,
                        title = "Help & Support",
                        titleColor = QuizoraTextDark,
                        onClick = { /* Help & Support action */ }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Color(0xFFF5F5F5),
                        thickness = 1.dp
                    )

                    // Item 4: Logout
                    ProfileMenuItem(
                        icon = Icons.AutoMirrored.Outlined.Logout,
                        title = "Logout",
                        titleColor = Color(0xFFD32F2F),
                        iconTint = Color(0xFFD32F2F),
                        onClick = { showLogoutDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }

        // Logout Confirmation Dialog
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = {
                    Text(
                        text = "Log Out",
                        fontWeight = FontWeight.Bold,
                        color = QuizoraTextDark
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to log out of your Quizora account?",
                        color = QuizoraTextGray
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showLogoutDialog = false
                            profileViewModel.logout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Log Out", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text(text = "Cancel", color = QuizoraTextDark)
                    }
                },
                containerColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    titleColor: Color,
    iconTint: Color = QuizoraTextDark,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = titleColor,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Navigate",
            tint = Color(0xFFBDBDBD),
            modifier = Modifier.size(20.dp)
        )
    }
}
