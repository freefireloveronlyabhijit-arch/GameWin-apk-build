package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EsportsColorScheme =
  darkColorScheme(
    primary = YellowAccent,
    onPrimary = NavyBlue,
    secondary = PurpleButton,
    onSecondary = TextPrimary,
    background = NavyBlue,
    onBackground = TextPrimary,
    surface = DarkCard,
    onSurface = TextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = TextSecondary,
    error = RedDanger,
    onError = TextPrimary
  )

@Composable
fun MyApplicationTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(colorScheme = EsportsColorScheme, typography = Typography, content = content)
}
