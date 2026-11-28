package com.example.quizora.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = QuizoraOrangePrimary,
    onPrimary = QuizoraCardWhite,
    primaryContainer = QuizoraOrangeSoft,
    onPrimaryContainer = QuizoraOrangeDark,
    secondary = QuizoraOrangeLight,
    onSecondary = QuizoraCardWhite,
    background = QuizoraBackground,
    onBackground = QuizoraTextDark,
    surface = QuizoraCardWhite,
    onSurface = QuizoraTextDark,
    error = QuizoraErrorRed,
    onError = QuizoraCardWhite
)

@Composable
fun QuizoraTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = QuizoraOrangeLight.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}