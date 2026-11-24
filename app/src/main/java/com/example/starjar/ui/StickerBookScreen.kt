package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R
import com.example.starjar.data.Sticker

@Composable
fun StickerBookScreen(vm: AppViewModel, onBack: () -> Unit) {
    val stickers by vm.stickers.collectAsStateWithLifecycle()
    val balanceValue by vm.balance.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(Palette.Cream).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BackButton(onBack)
            BalancePill(balanceValue ?: 0)
        }
        ScreenTitle(stringResource(R.string.stickers), Modifier.padding(vertical = 12.dp))

        if (stickers.isEmpty()) {
            Text(
                stringResource(R.string.no_stickers),
                fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(stickers, key = { it.id }) { StickerTile(it) }
        }
    }
}

@Composable
fun StickerTile(sticker: Sticker) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        StickerPicture(sticker.iconKey, 64.dp)
        Text(
            sticker.localName(),
            fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Palette.Ink,
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis
        )
    }
}
