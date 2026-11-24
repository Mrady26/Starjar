package com.example.starjar.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Toys
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.starjar.R
import androidx.compose.ui.res.stringResource
import com.example.starjar.data.ImageType
import com.example.starjar.data.ShopItem

@Composable
fun StarIcon(size: Dp, modifier: Modifier = Modifier) {
    Icon(Icons.Filled.Star, contentDescription = null, tint = Palette.Gold, modifier = modifier.size(size))
}

/** 56 dp round button (big enough for small fingers). */
@Composable
fun RoundIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = Palette.Sand
) {
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = Palette.Ink)
    }
}

@Composable
fun BackButton(onClick: () -> Unit, background: Color = Palette.Sand) {
    RoundIconButton(
        Icons.AutoMirrored.Filled.ArrowBack,
        stringResource(R.string.back),
        onClick,
        background = background
    )
}

@Composable
fun BalancePill(stars: Int) {
    Row(
        Modifier
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StarIcon(30.dp)
        Text("$stars", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
    }
}

@Composable
fun PriceRow(price: Int, big: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        StarIcon(if (big) 34.dp else 26.dp)
        Text(
            "$price",
            fontSize = if (big) 32.sp else 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Palette.Ink
        )
    }
}

@Composable
fun BigWideButton(
    label: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 72.dp,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = background,
            contentColor = contentColor,
            disabledContainerColor = background.copy(alpha = 0.45f),
            disabledContentColor = contentColor.copy(alpha = 0.75f)
        )
    ) {
        Text(label, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun BigIconButton(
    label: String,
    icon: ImageVector,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 128.dp,
    iconSize: Dp = 44.dp,
    labelSize: TextUnit = 22.sp,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = background, contentColor = contentColor)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(iconSize))
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = labelSize, fontWeight = FontWeight.ExtraBold)
        }
    }
}

val ItemIcons: Map<String, ImageVector> = linkedMapOf(
    "icecream" to Icons.Filled.Icecream,
    "car" to Icons.Filled.DirectionsCar,
    "book" to Icons.Filled.MenuBook,
    "pets" to Icons.Filled.Pets,
    "cake" to Icons.Filled.Cake,
    "ball" to Icons.Filled.SportsSoccer,
    "toys" to Icons.Filled.Toys,
    "movie" to Icons.Filled.Movie,
    "park" to Icons.Filled.Park,
    "art" to Icons.Filled.Brush
)

private val Pastels = listOf(
    Color(0xFFFFE3EA), Color(0xFFDDEBFF), Color(0xFFE3F5DC), Color(0xFFFFE9C7), Color(0xFFEBDDFB)
)

@Composable
fun ItemPicture(item: ShopItem, modifier: Modifier = Modifier, iconSize: Dp = 64.dp) {
    val shape = RoundedCornerShape(16.dp)
    if (item.imageType == ImageType.GALLERY) {
        val bitmap = remember(item.imageRef) { BitmapFactory.decodeFile(item.imageRef)?.asImageBitmap() }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier.clip(shape)
            )
            return
        }
    }
    val icon = ItemIcons[item.imageRef] ?: Icons.Filled.Star
    Box(
        modifier = modifier
            .clip(shape)
            .background(Pastels[(item.id % Pastels.size).toInt()]),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Palette.Ink, modifier = Modifier.size(iconSize))
    }
}

/** Arabic name when the app is in Arabic (and one exists), otherwise English. */
@Composable
fun ShopItem.localName(): String {
    val isArabic = LocalConfiguration.current.locales[0].language == "ar"
    return if (isArabic && nameAr.isNotBlank()) nameAr else nameEn.ifBlank { nameAr }
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        fontSize = 32.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Palette.Ink
    )
}

@Composable
fun HorizontalGap(width: Dp) = Spacer(Modifier.width(width))

@Composable
fun FullWidthText(text: String, color: Color = Palette.InkSoft, size: Int = 16, bold: Boolean = false) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth(),
        color = color,
        fontSize = size.sp,
        fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold
    )
}
