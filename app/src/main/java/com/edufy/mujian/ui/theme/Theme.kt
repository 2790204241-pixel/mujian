package com.edufy.mujian.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF0B0E13)
val Ink2 = Color(0xFF10151D)
val Card = Color(0xFF161D27)
val Card2 = Color(0xFF1E2835)
val Gold = Color(0xFFE9B44C)
val GoldSoft = Color(0xFFF5D38E)
val GoldDeep = Color(0xFF241B09)
val Teal = Color(0xFF5EC8BF)
val TextMain = Color(0xFFF2F5F9)
val TextSub = Color(0xFF95A2B3)
val Line = Color(0xFF283241)
val Danger = Color(0xFFE46A6A)

private val DarkColors = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF1E1604),
    primaryContainer = GoldDeep,
    onPrimaryContainer = GoldSoft,
    secondary = Teal,
    onSecondary = Color(0xFF03201E),
    secondaryContainer = Color(0xFF0D2A28),
    onSecondaryContainer = Color(0xFFB9EFE9),
    background = Ink,
    onBackground = TextMain,
    surface = Ink2,
    onSurface = TextMain,
    surfaceVariant = Card,
    onSurfaceVariant = TextSub,
    outline = Line,
    outlineVariant = Line,
    error = Danger,
    onError = Color.Black
)

@Composable
fun MujianTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
