package com.fitai.fitai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary    = TealPrimary,
    onPrimary  = Color.White,
    secondary  = CoralAccent,
    background = BackgroundLight,
    surface    = Color.White,
)

private val DarkColors = darkColorScheme(
    primary    = TealLight,
    onPrimary  = Color.Black,
    secondary  = CoralAccent,
    background = BackgroundDark,
    surface    = SurfaceDark,
)

@Composable
fun FitAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography  = FitAITypography,
        content     = content
    )
}
