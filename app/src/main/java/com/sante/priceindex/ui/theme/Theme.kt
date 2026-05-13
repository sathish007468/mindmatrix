package com.sante.priceindex.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF006D4C),
    secondary = Color(0xFF335C67),
    tertiary = Color(0xFFB88700),
    background = Color(0xFFF7FAF9),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF66D9A8),
    secondary = Color(0xFF9BC4CB),
    tertiary = Color(0xFFFFD166),
    background = Color(0xFF101815),
    surface = Color(0xFF17211D)
)

@Composable
fun SanteTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MaterialTheme.typography,
        content = content
    )
}
