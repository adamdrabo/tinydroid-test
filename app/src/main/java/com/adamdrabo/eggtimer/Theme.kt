package com.adamdrabo.eggtimer

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFFB85000),
    onPrimary = Color.White,
    background = Color(0xFFF3EFE6),
    onBackground = Color(0xFF231F18),
    surface = Color(0xFFFFFDF7),
    onSurface = Color(0xFF231F18),
    onSurfaceVariant = Color(0xFF6B6354),
    outline = Color(0xFFB9B09E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB02E),
    onPrimary = Color(0xFF2B1B00),
    background = Color(0xFF14120E),
    onBackground = Color(0xFFF3EDE0),
    surface = Color(0xFF221F19),
    onSurface = Color(0xFFF3EDE0),
    onSurfaceVariant = Color(0xFFB3A994),
    outline = Color(0xFF5E5747)
)

@Composable
fun EggTimerTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
