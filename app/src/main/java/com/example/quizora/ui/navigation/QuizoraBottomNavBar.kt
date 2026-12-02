package com.example.quizora.ui.navigation

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.quizora.ui.theme.QuizoraOrangePrimary
import com.example.quizora.ui.theme.QuizoraTextDark
import com.example.quizora.ui.theme.QuizoraTextGray

@Composable
fun QuizoraBottomNavBar(
    navController: NavController,
    currentRoute: String
) {
    NavigationBar(
        containerColor = Color(0xFFFFFDF9),
        tonalElevation = 8.dp,
        modifier = Modifier.height(68.dp)
    ) {

        // 1. Home Tab
        NavigationBarItem(
            selected = currentRoute == Screen.Home.route,
            onClick = {
                if (currentRoute != Screen.Home.route) {
                    if (!navController.popBackStack(Screen.Home.route, inclusive = false)) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = {
                Text(
                    text = "Home",
                    fontSize = 12.sp,
                    fontWeight = if (currentRoute == Screen.Home.route) FontWeight.Bold else FontWeight.Medium
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = QuizoraOrangePrimary,
                selectedTextColor = QuizoraTextDark,
                unselectedIconColor = QuizoraTextGray,
                unselectedTextColor = QuizoraTextGray,
                indicatorColor = Color(0xFFFFE0B2).copy(alpha = 0.5f)
            )
        )

        // 2. History Tab
        NavigationBarItem(
            selected = currentRoute == Screen.History.route,
            onClick = {
                if (currentRoute != Screen.History.route) {
                    navController.navigate(Screen.History.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "History",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = {
                Text(
                    text = "History",
                    fontSize = 12.sp,
                    fontWeight = if (currentRoute == Screen.History.route) FontWeight.Bold else FontWeight.Medium
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = QuizoraOrangePrimary,
                selectedTextColor = QuizoraTextDark,
                unselectedIconColor = QuizoraTextGray,
                unselectedTextColor = QuizoraTextGray,
                indicatorColor = Color(0xFFFFE0B2).copy(alpha = 0.5f)
            )
        )

        // 3. Profile Tab
        NavigationBarItem(
            selected = currentRoute == Screen.Profile.route,
            onClick = {
                if (currentRoute != Screen.Profile.route) {
                    navController.navigate(Screen.Profile.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = {
                Text(
                    text = "Profile",
                    fontSize = 12.sp,
                    fontWeight = if (currentRoute == Screen.Profile.route) FontWeight.Bold else FontWeight.Medium
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = QuizoraOrangePrimary,
                selectedTextColor = QuizoraTextDark,
                unselectedIconColor = QuizoraTextGray,
                unselectedTextColor = QuizoraTextGray,
                indicatorColor = Color(0xFFFFE0B2).copy(alpha = 0.5f)
            )
        )
    }
}
