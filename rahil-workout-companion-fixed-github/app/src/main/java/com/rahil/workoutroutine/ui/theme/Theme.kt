package com.rahil.workoutroutine.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = Mint,
    secondary = Sand,
    tertiary = Coral,
    background = DeepBlue,
    surface = SkyBlue,
)

private val LightColors = lightColorScheme(
    primary = DeepBlue,
    secondary = SkyBlue,
    tertiary = Coral,
    background = Sand,
    surface = androidx.compose.ui.graphics.Color.White,
)

@Composable
fun WorkoutRoutineTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content,
    )
}
