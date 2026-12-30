package com.example.suitmedia_assignment.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SuitmediaLightColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    onPrimary = White,
    secondary = BackIconPurple,
    onSecondary = White,
    background = White,
    onBackground = PrimaryText,
    surface = White,
    onSurface = PrimaryText,
    onSurfaceVariant = SecondaryText,
    outline = DividerColor
)

@Composable
fun Suitmedia_assignmentTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SuitmediaLightColorScheme,
        typography = Typography,
        content = content
    )
}
