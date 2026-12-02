package com.example.quizora.ui.navigation

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.quizora.ui.theme.QuizoraOrangePrimary
import com.example.quizora.ui.theme.QuizoraTextDark
import com.example.quizora.ui.theme.QuizoraTextGray

private data class TeacherNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val teacherNavItems = listOf(
    TeacherNavItem(
        route = Screen.TeacherDashboard.route,
        label = "Home",
        selectedIcon = Icons.Default.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    TeacherNavItem(
        route = Screen.TeacherManageQuizzes.route,
        label = "Quizzes",
        selectedIcon = Icons.Default.Description,
        unselectedIcon = Icons.Outlined.Description
    ),
    TeacherNavItem(
        route = Screen.TeacherStudents.route,
        label = "Students",
        selectedIcon = Icons.Default.Group,
        unselectedIcon = Icons.Outlined.Group
    ),
    TeacherNavItem(
        route = Screen.TeacherProfile.route,
        label = "Profile",
        selectedIcon = Icons.Default.Person,
        unselectedIcon = Icons.Outlined.Person
    )
)

/**
 * Persistent 4-tab bottom navigation bar for Teacher & Admin portal screens.
 */
@Composable
fun TeacherBottomNavBar(
    navController: NavController,
    currentRoute: String
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = QuizoraOrangePrimary,
        selectedTextColor = QuizoraTextDark,
        unselectedIconColor = QuizoraTextGray,
        unselectedTextColor = QuizoraTextGray,
        indicatorColor = Color(0xFFFFE0B2).copy(alpha = 0.5f)
    )

    NavigationBar(
        containerColor = Color(0xFFFFFDF9),
        tonalElevation = 8.dp,
        modifier = Modifier.height(68.dp)
    ) {
        teacherNavItems.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (!isSelected) {
                        if (item.route == Screen.TeacherDashboard.route) {
                            navController.navigate(Screen.TeacherDashboard.route) {
                                popUpTo(Screen.TeacherDashboard.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            navController.navigate(item.route) {
                                popUpTo(Screen.TeacherDashboard.route) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = itemColors
            )
        }
    }
}
