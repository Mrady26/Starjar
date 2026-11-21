package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R

@Composable
fun WishesScreen(vm: AppViewModel, onBack: () -> Unit) {
    val balanceValue by vm.balance.collectAsStateWithLifecycle()
    val balance = balanceValue ?: 0
    val wishes by vm.wishes.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(Palette.Cream).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BackButton(onBack)
            BalancePill(balance)
        }
        ScreenTitle(stringResource(R.string.my_wishes), Modifier.padding(vertical = 12.dp))

        if (wishes.isEmpty()) {
            Text(
                stringResource(R.string.no_wishes),
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Palette.InkSoft
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(wishes, key = { it.order.id }) { wish ->
                    val price = wish.item.starPrice
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ItemPicture(wish.item, Modifier.size(92.dp), iconSize = 52.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                wish.item.localName(),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Palette.Ink
                            )
                            PriceRow(price)
                            if (balance >= price) {
                                BigWideButton(
                                    stringResource(R.string.ask_now),
                                    Palette.Gold, Palette.Ink,
                                    height = 52.dp
                                ) { vm.askNow(wish) }
                            } else {
                                LinearProgressIndicator(
                                    progress = { balance.toFloat() / price },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(7.dp)),
                                    color = Palette.Gold,
                                    trackColor = Palette.Track
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
