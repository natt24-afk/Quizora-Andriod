package com.example.quizora.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizora.R
import com.example.quizora.data.remote.RetrofitClient
import com.example.quizora.ui.theme.QuizoraCardWhite
import com.example.quizora.ui.theme.QuizoraErrorRed
import com.example.quizora.ui.theme.QuizoraOrangeDark
import com.example.quizora.ui.theme.QuizoraOrangePrimary
import com.example.quizora.ui.theme.QuizoraOrangeSoft
import com.example.quizora.ui.theme.QuizoraTextDark
import com.example.quizora.ui.theme.QuizoraTextGray

private class ProfileHeaderPaths {
    var cachedWidth: Float = -1f
    var cachedHeight: Float = -1f
    val leftBlob = Path()
    val rightBlob = Path()
    val wave = Path()
}

/**
 * Shared warm-orange curved header with centered overlapping initial-letter avatar,
 * used by both Student and Teacher profile screens.
 */
@Composable
fun ProfileCurvedHeader(initialLetter: String) {
    val headerPaths = remember { ProfileHeaderPaths() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFF9F1C))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (headerPaths.cachedWidth != size.width || headerPaths.cachedHeight != size.height) {
                    headerPaths.cachedWidth = size.width
                    headerPaths.cachedHeight = size.height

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
            color = QuizoraOrangeSoft,
            border = BorderStroke(4.dp, Color.White),
            shadowElevation = 5.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initialLetter,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = QuizoraOrangeDark
                )
            }
        }
    }
}

/**
 * Shared profile action menu row.
 */
@Composable
fun ProfileActionMenuItem(
    icon: ImageVector,
    title: String,
    titleColor: Color = QuizoraTextDark,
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

/**
 * Shared Edit Profile dialog used by both Student and Teacher profiles.
 */
@Composable
fun EditProfileDialog(
    initialFullName: String,
    initialEmail: String,
    initialSchoolId: String,
    schoolIdLabel: String,
    onDismiss: () -> Unit,
    onSave: (fullName: String, email: String, schoolId: String) -> Unit
) {
    var nameInput by remember { mutableStateOf(initialFullName) }
    var emailInput by remember { mutableStateOf(initialEmail) }
    var schoolIdInput by remember { mutableStateOf(initialSchoolId) }
    var dialogError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = QuizoraCardWhite,
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold, color = QuizoraTextDark) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (dialogError != null) {
                    Text(text = dialogError!!, color = QuizoraErrorRed, fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = schoolIdInput,
                    onValueChange = { schoolIdInput = it },
                    label = { Text(schoolIdLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        nameInput.isBlank() -> dialogError = "Full name is required."
                        !emailInput.contains("@") -> dialogError = "Enter a valid email address."
                        else -> onSave(nameInput, emailInput, schoolIdInput)
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
            ) {
                Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = QuizoraTextDark)
            }
        }
    )
}

/**
 * Shared Change Password dialog used by both Student and Teacher profiles.
 */
@Composable
fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onUpdate: (newPassword: String) -> Unit
) {
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var passError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = QuizoraCardWhite,
        title = { Text("Change Password", fontWeight = FontWeight.Bold, color = QuizoraTextDark) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (passError != null) {
                    Text(text = passError!!, color = QuizoraErrorRed, fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPass,
                    onValueChange = { confirmPass = it },
                    label = { Text("Confirm Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        newPass.length < 6 -> passError = "Password must be at least 6 characters."
                        newPass != confirmPass -> passError = "Passwords do not match."
                        else -> onUpdate(newPass)
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
            ) {
                Text("Update", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = QuizoraTextDark)
            }
        }
    )
}

/**
 * Shared Settings info dialog used by both Student and Teacher profiles.
 */
@Composable
fun QuizoraSettingsDialog(
    role: String,
    username: String,
    portalLabel: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = QuizoraCardWhite,
        title = { Text("Quizora Settings", fontWeight = FontWeight.Bold, color = QuizoraTextDark) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Account Role: ${role.replaceFirstChar { it.uppercaseChar() }}",
                    color = QuizoraTextDark
                )
                Text(
                    "Username: @${username.ifBlank { "user" }}",
                    color = QuizoraTextGray
                )
                Text(
                    "API Server: ${RetrofitClient.DISPLAY_SERVER_URL}",
                    color = QuizoraTextGray,
                    fontSize = 13.sp
                )
                Text(
                    "Version: 1.0 ($portalLabel)",
                    color = QuizoraTextGray,
                    fontSize = 13.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
            ) {
                Text("Close", color = Color.White)
            }
        }
    )
}

/**
 * Shared Help & Support dialog with role-specific guidance bullets.
 */
@Composable
fun HelpSupportDialog(
    tips: List<String>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = QuizoraCardWhite,
        title = { Text("Help & Support", fontWeight = FontWeight.Bold, color = QuizoraTextDark) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tips.forEachIndexed { index, tip ->
                    Text(
                        text = "• $tip",
                        color = if (index == 0) QuizoraTextDark else QuizoraTextGray,
                        fontSize = 13.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = QuizoraOrangePrimary)
            ) {
                Text("Got it", color = Color.White)
            }
        }
    )
}

/**
 * Shared Logout confirmation dialog.
 */
@Composable
fun LogoutConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Log Out", fontWeight = FontWeight.Bold, color = QuizoraTextDark) },
        text = {
            Text(
                "Are you sure you want to log out of your Quizora account?",
                color = QuizoraTextGray
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
            ) {
                Text("Log Out", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = QuizoraTextDark)
            }
        }
    )
}
