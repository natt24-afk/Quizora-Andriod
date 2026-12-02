package com.example.quizora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.quizora.ui.components.ChangePasswordDialog
import com.example.quizora.ui.components.EditProfileDialog
import com.example.quizora.ui.components.HelpSupportDialog
import com.example.quizora.ui.components.LogoutConfirmationDialog
import com.example.quizora.ui.components.ProfileActionMenuItem
import com.example.quizora.ui.components.ProfileCurvedHeader
import com.example.quizora.ui.components.QuizoraSettingsDialog
import com.example.quizora.ui.navigation.Screen
import com.example.quizora.ui.navigation.TeacherBottomNavBar
import com.example.quizora.ui.theme.*
import com.example.quizora.ui.viewmodel.TeacherProfileViewModel

@Composable
fun TeacherProfileScreen(
    navController: NavController,
    viewModel: TeacherProfileViewModel = viewModel()
) {
    val state = viewModel.uiState
    var showEditDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    LaunchedEffect(state.isLoggedOut) {
        if (state.isLoggedOut) {
            navController.navigate(Screen.SignIn.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    LaunchedEffect(state.successMessage, state.errorMessage) {
        val msg = state.successMessage ?: state.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val initialLetter = state.fullName
        .trim()
        .firstOrNull { it.isLetter() }
        ?.uppercaseChar()
        ?.toString() ?: "T"

    Scaffold(
        bottomBar = {
            TeacherBottomNavBar(
                navController = navController,
                currentRoute = Screen.TeacherProfile.route
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color(0xFFFFFDF9)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Top Orange Curved Header + Overlapping Initial Avatar (Same layout as Student Profile)
            ProfileCurvedHeader(initialLetter = initialLetter)

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Teacher Details: Full Name, Email, Teacher ID Pill
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.fullName.ifBlank { "Teacher" },
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuizoraTextDark
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = state.email.ifBlank { "teacher@example.com" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = QuizoraTextGray
                )

                Spacer(modifier = Modifier.height(14.dp))

                val displayId = state.schoolId.ifBlank { "TCH-2025-001" }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFFFE0B2).copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "Teacher ID: $displayId",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = QuizoraTextDark,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Action / Menu Card (Same card style as Student Profile)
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
                    ProfileActionMenuItem(
                        icon = Icons.Outlined.Edit,
                        title = "Edit Profile",
                        onClick = { showEditDialog = true }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Color(0xFFF5F5F5),
                        thickness = 1.dp
                    )

                    ProfileActionMenuItem(
                        icon = Icons.Outlined.Lock,
                        title = "Change Password",
                        onClick = { showPasswordDialog = true }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Color(0xFFF5F5F5),
                        thickness = 1.dp
                    )

                    ProfileActionMenuItem(
                        icon = Icons.Outlined.Settings,
                        title = "Settings",
                        onClick = { showSettingsDialog = true }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Color(0xFFF5F5F5),
                        thickness = 1.dp
                    )

                    ProfileActionMenuItem(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = "Help & Support",
                        onClick = { showHelpDialog = true }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = Color(0xFFF5F5F5),
                        thickness = 1.dp
                    )

                    ProfileActionMenuItem(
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
    }

    // 1. Edit Profile Dialog
    if (showEditDialog) {
        EditProfileDialog(
            initialFullName = state.fullName,
            initialEmail = state.email,
            initialSchoolId = state.schoolId,
            schoolIdLabel = "Teacher ID",
            onDismiss = { showEditDialog = false },
            onSave = { nameInput, emailInput, schoolIdInput ->
                showEditDialog = false
                viewModel.updateProfile(nameInput, emailInput, schoolIdInput)
            }
        )
    }

    // 2. Change Password Dialog
    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onUpdate = { newPass ->
                showPasswordDialog = false
                viewModel.changePassword(newPass)
            }
        )
    }

    // 3. Settings Info Dialog
    if (showSettingsDialog) {
        QuizoraSettingsDialog(
            role = state.role,
            username = state.username,
            portalLabel = "Teacher Portal",
            onDismiss = { showSettingsDialog = false }
        )
    }

    // 4. Help & Support Dialog
    if (showHelpDialog) {
        HelpSupportDialog(
            tips = listOf(
                "Create, edit, draft, or publish quizzes and manage questions from the Quizzes tab.",
                "Only published quizzes with questions appear in students' Home and Browse feeds.",
                "Track recent quiz submissions on Dashboard and manage student accounts in the Students tab."
            ),
            onDismiss = { showHelpDialog = false }
        )
    }

    // 5. Logout Confirmation Dialog
    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
            }
        )
    }
}
