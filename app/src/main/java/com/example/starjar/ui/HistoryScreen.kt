package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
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
import com.example.starjar.data.TransactionType
import java.text.DateFormat
import java.util.Date

@Composable
fun HistoryScreen(vm: AppViewModel, onBack: () -> Unit) {
    val history by vm.history.collectAsStateWithLifecycle()
    val format = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)

    Column(Modifier.fillMaxSize().background(Palette.Lavender).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BackButton(onBack, background = Palette.LavenderDark)
            ScreenTitle(stringResource(R.string.history))
        }

        if (history.isEmpty()) {
            Text(
                stringResource(R.string.no_history),
                modifier = Modifier.padding(top = 20.dp),
                fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft
            )
        }

        LazyColumn(
            Modifier.padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(history, key = { it.id }) { t ->
                val award = t.type == TransactionType.AWARD
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        if (award) Icons.Filled.Star else Icons.Filled.ShoppingCart,
                        contentDescription = null,
                        tint = if (award) Palette.GoldDeep else Palette.Purple,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            t.reason ?: stringResource(if (award) R.string.awarded else R.string.purchased),
                            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Palette.Ink
                        )
                        Text(
                            format.format(Date(t.timestamp)),
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft
                        )
                    }
                    Text(
                        if (t.amount > 0) "+${t.amount}" else "${t.amount}",
                        fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink
                    )
                }
            }
        }
    }
}
