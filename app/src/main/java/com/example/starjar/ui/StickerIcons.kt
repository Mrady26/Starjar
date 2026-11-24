package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.starjar.data.Sticker
import com.example.starjar.data.TreasureOption

val StickerIcons: Map<String, ImageVector> = linkedMapOf(
    "star" to Icons.Filled.Star,
    "trophy" to Icons.Filled.EmojiEvents,
    "heart" to Icons.Filled.Favorite,
    "rocket" to Icons.Filled.RocketLaunch,
    "sun" to Icons.Filled.WbSunny,
    "flower" to Icons.Filled.LocalFlorist,
    "music" to Icons.Filled.MusicNote,
    "thumb" to Icons.Filled.ThumbUp,
    "cake" to Icons.Filled.Cake,
    "pets" to Icons.Filled.Pets
)

private val StickerColors = listOf(
    Color(0xFFFFE9C7), Color(0xFFDDEBFF), Color(0xFFFFE3EA), Color(0xFFE3F5DC), Color(0xFFEBDDFB)
)

@Composable
fun StickerPicture(iconKey: String, size: Dp = 72.dp, modifier: Modifier = Modifier) {
    val index = StickerIcons.keys.indexOf(iconKey).coerceAtLeast(0) % StickerColors.size
    Box(
        modifier = modifier.size(size).clip(CircleShape).background(StickerColors[index]),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            StickerIcons[iconKey] ?: Icons.Filled.Star,
            contentDescription = null,
            tint = Palette.Ink,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

@Composable
fun TreasurePicture(iconKey: String, size: Dp = 72.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(size).clip(CircleShape).background(Color(0xFFFFE9C7)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            ItemIcons[iconKey] ?: Icons.Filled.Star,
            contentDescription = null,
            tint = Palette.Ink,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

@Composable
fun Sticker.localName(): String {
    val isArabic = LocalConfiguration.current.locales[0].language == "ar"
    return if (isArabic && titleAr.isNotBlank()) titleAr else titleEn.ifBlank { titleAr }
}

@Composable
fun TreasureOption.localName(): String {
    val isArabic = LocalConfiguration.current.locales[0].language == "ar"
    return if (isArabic && titleAr.isNotBlank()) titleAr else titleEn.ifBlank { titleAr }
}
