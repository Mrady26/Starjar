package com.example.starjar.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChildHomeScreen(
    vm: AppViewModel,
    onShop: () -> Unit,
    onWishes: () -> Unit,
    onDay: () -> Unit,
    onAdventure: () -> Unit,
    onStickers: () -> Unit,
    onParent: () -> Unit
) {
    val balance by vm.balance.collectAsStateWithLifecycle()
    val child by vm.child.collectAsStateWithLifecycle()
    val adventure by vm.adventure.collectAsStateWithLifecycle()
    val unseen by vm.unseenStickers.collectAsStateWithLifecycle()
    val stars = balance

    Column(
        Modifier.fillMaxSize().background(Palette.Cream).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hidden parent entry: long-press so a small child can't open it by accident.
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChildAvatar(child?.photoPath, 56.dp)
                Text(child?.name.orEmpty(), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
            }
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Palette.Sand)
                    .combinedClickable(onClick = {}, onLongClick = onParent),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Lock, stringResource(R.string.parent_area), tint = Palette.Ink)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            StarIcon(52.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                "${stars ?: 0}",
                fontSize = 76.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Palette.Ink
            )
        }
        Text(
            stringResource(R.string.my_stars),
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Palette.InkSoft
        )

        adventure?.let {
            Spacer(Modifier.height(10.dp))
            AdventureStrip(it, onClick = onAdventure)
        }

        Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            if (stars != null) {
                StarJar(
                    stars = stars,
                    initialPrevious = vm.lastSeenStars ?: stars,
                    onSeen = { vm.lastSeenStars = it },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        BigWideButton(
            stringResource(R.string.my_day),
            Palette.Gold, Palette.Ink,
            Modifier.padding(bottom = 14.dp),
            height = 80.dp,
            onClick = onDay
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigIconButton(
                stringResource(R.string.shop), Icons.Filled.ShoppingCart,
                Palette.Purple, androidx.compose.ui.graphics.Color.White,
                Modifier.weight(1f), height = 104.dp, iconSize = 36.dp, labelSize = 16.sp,
                onClick = onShop
            )
            BigIconButton(
                stringResource(R.string.my_wishes), Icons.Filled.Favorite,
                Palette.Coral, Palette.CoralInk,
                Modifier.weight(1f), height = 104.dp, iconSize = 36.dp, labelSize = 16.sp,
                onClick = onWishes
            )
            BigIconButton(
                stringResource(R.string.stickers), Icons.Filled.Star,
                Palette.Gold, Palette.Ink,
                Modifier.weight(1f), height = 104.dp, iconSize = 36.dp, labelSize = 16.sp,
                onClick = onStickers
            )
        }
    }

    unseen.firstOrNull()?.let { sticker ->
        StickerCelebration(sticker) { vm.markStickerSeen(sticker.id) }
    }
}
