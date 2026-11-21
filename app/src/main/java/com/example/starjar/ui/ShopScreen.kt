package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R
import com.example.starjar.data.ShopItem
import com.example.starjar.data.WishResult

@Composable
fun ShopScreen(vm: AppViewModel, onBack: () -> Unit, onWishes: () -> Unit) {
    val balanceValue by vm.balance.collectAsStateWithLifecycle()
    val balance = balanceValue ?: 0
    val shopItems by vm.shopItems.collectAsStateWithLifecycle()
    val activeIds by vm.activeItemIds.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<ShopItem?>(null) }
    val speak = rememberSpeaker()

    Column(Modifier.fillMaxSize().background(Palette.Cream).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BackButton(onBack)
            BalancePill(balance)
        }
        ScreenTitle(stringResource(R.string.shop), Modifier.padding(vertical = 12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(shopItems, key = { it.id }) { item ->
                ItemCard(item, balance, item.id in activeIds) { name ->
                    speak(name)
                    selected = item
                }
            }
        }

        BigWideButton(
            stringResource(R.string.my_wishes),
            Palette.Coral, Palette.CoralInk,
            Modifier.padding(top = 12.dp),
            onClick = onWishes
        )
    }

    selected?.let { item ->
        ItemDialog(item, balance, item.id in activeIds, vm) { selected = null }
    }
}

@Composable
private fun ItemCard(item: ShopItem, balance: Int, active: Boolean, onClick: (String) -> Unit) {
    val name = item.localName()
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .clickable { onClick(name) }
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box {
            ItemPicture(item, Modifier.fillMaxWidth().height(118.dp))
            if (active) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = Palette.Coral)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PriceRow(item.starPrice)
            if (balance < item.starPrice) {
                LinearProgressIndicator(
                    progress = { balance.toFloat() / item.starPrice },
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = Palette.Gold,
                    trackColor = Palette.Track
                )
            }
        }
        Text(
            name,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Palette.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ItemDialog(
    item: ShopItem,
    balance: Int,
    active: Boolean,
    vm: AppViewModel,
    onClose: () -> Unit
) {
    var result by remember { mutableStateOf<WishResult?>(null) }
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ItemPicture(item, Modifier.fillMaxWidth().height(200.dp), iconSize = 110.dp)
            Text(
                item.localName(),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Palette.Ink,
                textAlign = TextAlign.Center
            )
            PriceRow(item.starPrice, big = true)

            val current = result
            if (current == null) {
                if (balance < item.starPrice) {
                    Text(
                        stringResource(R.string.need_more, item.starPrice - balance),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Palette.InkSoft
                    )
                }
                BigWideButton(
                    if (active) stringResource(R.string.already_asked) else stringResource(R.string.i_want_this),
                    Palette.Purple, Color.White,
                    enabled = !active
                ) { vm.wish(item) { result = it } }
            } else {
                Text(
                    stringResource(
                        when (current) {
                            WishResult.REQUESTED -> R.string.wish_sent
                            WishResult.SAVED -> R.string.wish_saved
                            WishResult.DUPLICATE -> R.string.already_asked
                        }
                    ),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Palette.Ink,
                    textAlign = TextAlign.Center
                )
                BigWideButton(stringResource(R.string.ok), Palette.Gold, Palette.Ink, onClick = onClose)
            }
        }
    }
}
