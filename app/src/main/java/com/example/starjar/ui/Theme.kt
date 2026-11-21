package com.example.starjar.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object Palette {
    val Gold = Color(0xFFFFC12E)
    val GoldDeep = Color(0xFFE59A00)
    val Cream = Color(0xFFFFF4D9)
    val Sand = Color(0xFFF2E3B8)
    val Track = Color(0xFFEADFC0)
    val Purple = Color(0xFF6C4DD8)
    val Lavender = Color(0xFFEFEAF8)
    val LavenderDark = Color(0xFFDCD3F0)
    val Coral = Color(0xFFFF9F7A)
    val CoralInk = Color(0xFF3A1A12)
    val Ink = Color(0xFF2B1B4D)
    val InkSoft = Color(0xFF5A4A85)
}

@Composable
fun StarJarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Palette.Purple,
            onPrimary = Color.White,
            secondary = Palette.Gold,
            background = Palette.Cream,
            surface = Color.White,
            onSurface = Palette.Ink
        ),
        content = content
    )
}
