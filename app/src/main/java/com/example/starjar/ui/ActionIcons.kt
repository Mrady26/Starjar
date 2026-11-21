package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shower
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Toys
import androidx.compose.material.icons.filled.WaterDrop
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
import com.example.starjar.data.DailyAction

val ActionIcons: Map<String, ImageVector> = linkedMapOf(
    "teeth" to Icons.Filled.Brush,
    "bed" to Icons.Filled.Bed,
    "clean" to Icons.Filled.CleaningServices,
    "restaurant" to Icons.Filled.Restaurant,
    "bath" to Icons.Filled.Shower,
    "book" to Icons.Filled.MenuBook,
    "toys" to Icons.Filled.Toys,
    "kind" to Icons.Filled.Favorite,
    "school" to Icons.Filled.School,
    "water" to Icons.Filled.WaterDrop
)

private val ActionColors = listOf(
    Color(0xFFDDEBFF), Color(0xFFFFE3EA), Color(0xFFE3F5DC), Color(0xFFFFE9C7), Color(0xFFEBDDFB)
)

@Composable
fun ActionPicture(iconKey: String, modifier: Modifier = Modifier, boxSize: Dp = 72.dp) {
    val index = ActionIcons.keys.indexOf(iconKey).coerceAtLeast(0) % ActionColors.size
    Box(
        modifier = modifier
            .size(boxSize)
            .clip(CircleShape)
            .background(ActionColors[index]),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            ActionIcons[iconKey] ?: Icons.Filled.Star,
            contentDescription = null,
            tint = Palette.Ink,
            modifier = Modifier.size(boxSize * 0.55f)
        )
    }
}

/** Arabic name when the app is in Arabic (and one exists), otherwise English. */
@Composable
fun DailyAction.localName(): String {
    val isArabic = LocalConfiguration.current.locales[0].language == "ar"
    return if (isArabic && nameAr.isNotBlank()) nameAr else nameEn.ifBlank { nameAr }
}
