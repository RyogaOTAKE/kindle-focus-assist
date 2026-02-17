package com.ryogaotake.kindlefocusassist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF4E6E5D),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFF2A65A),
    onSecondary = Color(0xFF3D2B1F),
    background = Color(0xFFF8F4F0),
    onBackground = Color(0xFF2B2B2B),
    surface = Color(0xFFFFFBF7),
    onSurface = Color(0xFF2B2B2B)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9BC5A8),
    onPrimary = Color(0xFF1C2A22),
    secondary = Color(0xFFE4B17A),
    onSecondary = Color(0xFF2B2117),
    background = Color(0xFF111514),
    onBackground = Color(0xFFE6E1DD),
    surface = Color(0xFF181C1B),
    onSurface = Color(0xFFE6E1DD)
)

@Composable
fun KindleFocusAssistTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (androidx.compose.foundation.isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}
