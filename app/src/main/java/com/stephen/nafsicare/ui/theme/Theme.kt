package com.stephen.nafsicare.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NafsiCareColorScheme = darkColorScheme(
    primary = MintGreen,
    secondary = ElectricBlue,
    background = NavyDark,
    surface = NavyMedium,
    onPrimary = NavyDark,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    error = ErrorRed
)

/**
 * NafsiCareTheme provides a consistent dark aesthetic.
 * Updated to support Immersive Edge-to-Edge experience (Task 1).
 */
@Composable
fun NafsiCareTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = NafsiCareColorScheme,
        typography = Typography,
        content = content
    )
}
