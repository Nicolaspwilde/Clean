package com.example.pomodorotimerfornothing.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Nothing Theme - Dark Mode
private val DarkColorScheme = darkColorScheme(
    primary = NothingAccent,
    secondary = NothingTextSecondary,
    tertiary = NothingAccent,
    background = NothingBlack,
    surface = NothingGray,
    onPrimary = NothingWhite,
    onSecondary = NothingWhite,
    onTertiary = NothingWhite,
    onBackground = NothingTextPrimary,
    onSurface = NothingTextPrimary,
    surfaceVariant = NothingLightGray,
    onSurfaceVariant = NothingTextSecondary
)

// Nothing Theme - Light Mode
private val LightColorScheme = lightColorScheme(
    primary = NothingAccent,
    secondary = LightTextSecondary,
    tertiary = NothingAccent,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = NothingWhite,
    onSecondary = LightTextPrimary,
    onTertiary = NothingWhite,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary
)

@Composable
fun PomodoroTimerForNothingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}