package com.pecouples.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = NotesBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0B2A4A),
    onPrimaryContainer = Color(0xFFD6E9FF),
    secondary = NotesYellow,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF3A3320),
    onSecondaryContainer = NotesYellow,
    background = NotesBackground,
    onBackground = NotesTextPrimary,
    surface = NotesSurface,
    onSurface = NotesTextPrimary,
    surfaceVariant = NotesSurfaceElevated,
    onSurfaceVariant = NotesTextSecondary,
    surfaceContainer = NotesSurface,
    surfaceContainerHigh = NotesSurfaceElevated,
    surfaceContainerHighest = NotesSurfaceHigh,
    outline = NotesOutline,
    outlineVariant = NotesSurfaceElevated
)

/**
 * The app intentionally uses a permanent dark theme, matching the
 * minimalist Apple Notes look.
 */
@Composable
fun PecouplesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = PecouplesTypography,
        content = content
    )
}
