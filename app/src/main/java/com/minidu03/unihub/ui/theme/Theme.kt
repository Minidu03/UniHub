package com.minidu03.unihub.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = NavyDark,
    onPrimary = CardWhite,
    primaryContainer = NavyLight,
    onPrimaryContainer = Gold,
    secondary = Gold,
    onSecondary = NavyDark,
    secondaryContainer = GoldLight,
    onSecondaryContainer = NavyDark,
    tertiary = Teal,
    onTertiary = CardWhite,
    background = BackgroundWarm,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = BackgroundWarm,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = CardWhite,
)

private val DarkColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = NavyDark,
    secondary = GoldLight,
    background = NavyDark,
    surface = NavyMedium,
    onBackground = CardWhite,
    onSurface = CardWhite,
)

@Composable
fun UniHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = NavyDark.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}