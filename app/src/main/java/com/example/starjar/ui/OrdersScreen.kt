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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R
import com.example.starjar.data.OrderStatus
import com.example.starjar.data.OrderWithItem
import kotlinx.coroutines.delay

@Composable
fun OrdersScreen(vm: AppViewModel, onBack: () -> Unit) {
    val open by vm.openOrders.collectAsStateWithLifecycle()
    val wishes by vm.wishes.collectAsStateWithLifecycle()
    val balanceValue by vm.balance.collectAsStateWithLifecycle()
    val balance = balanceValue ?: 0
    var notEnough by remember { mutableStateOf(false) }

    LaunchedEffect(notEnough) {
        if (notEnough) {
            delay(2500)
            notEnough = false
        }
    }

    Column(Modifier.fillMaxSize().background(Palette.Lavender).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BackButton(onBack, background = Palette.LavenderDark)
            ScreenTitle(stringResource(R.string.orders))
        }

        if (notEnough) {
            Text(
                stringResource(R.string.not_enough),
                modifier = Modifier.padding(top = 12.dp),
                fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Palette.Ink
            )
        }

        if (open.isEmpty() && wishes.isEmpty()) {
            Text(
                stringResource(R.string.no_orders),
                modifier = Modifier.padding(top = 20.dp),
                fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft
            )
        }

        LazyColumn(
            Modifier.weight(1f).padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(open, key = { it.order.id }) { o ->
                OrderCard(
                    o,
                    onApprove = { vm.approve(o.order.id) },
                    onDecline = { vm.decline(o.order.id) },
                    onCancel = { vm.cancelApproved(o.order.id) },
                    onBought = { vm.markBought(o.order.id) { ok -> if (!ok) notEnough = true } }
                )
            }
            if (wishes.isNotEmpty()) {
                item {
                    Text(
                        stringResource(R.string.saved_wishes),
                        fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Palette.InkSoft,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(wishes, key = { it.order.id }) { w ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ItemPicture(w.item, Modifier.size(56.dp), iconSize = 32.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(w.item.localName(), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
                            if (balance < w.item.starPrice) {
                                LinearProgressIndicator(
                                    progress = { balance.toFloat() / w.item.starPrice },
                                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                                    color = Palette.Gold,
                                    trackColor = Palette.Track
                                )
                            }
                        }
                        RoundIconButton(
                            Icons.Filled.Close,
                            stringResource(R.string.remove),
                            onClick = { vm.removeWish(w.order.id) },
                            background = Palette.LavenderDark
                        )
                    }
                }
            }
        }

        Text(
            stringResource(R.string.deduct_note),
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OrderCard(
    o: OrderWithItem,
    onApprove: () -> Unit,
    onDecline: () -> Unit,
    onCancel: () -> Unit,
    onBought: () -> Unit
) {
    val approved = o.order.status == OrderStatus.APPROVED
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            ItemPicture(o.item, Modifier.size(76.dp), iconSize = 44.dp)
            Column(Modifier.weight(1f)) {
                Text(o.item.localName(), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
                PriceRow(o.item.starPrice)
            }
            Text(
                stringResource(if (approved) R.string.approved else R.string.new_wish),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (approved) Color(0xFFFFE9C7) else Palette.Purple)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (approved) Color(0xFF3A2A00) else Color.White
            )
        }
        if (approved) {
            Text(stringResource(R.string.buy_offline), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(stringResource(R.string.cancel), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Coral)
                }
                BigWideButton(stringResource(R.string.mark_bought), Palette.Gold, Palette.Ink, Modifier.weight(1f).height(60.dp), onClick = onBought)
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDecline,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(stringResource(R.string.decline), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
                }
                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Palette.Purple, contentColor = Color.White)
                ) {
                    Text(stringResource(R.string.approve), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
