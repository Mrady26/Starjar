package com.example.starjar.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.starjar.R
import kotlinx.coroutines.launch

private class GuideCard(val icon: ImageVector?, val title: Int, val body: Int)

/** First-run guide: swipeable picture cards, ending in "Set up now". */
@Composable
fun GuideScreen(onSetup: () -> Unit, onSkip: () -> Unit) {
    val cards = remember {
        listOf(
            GuideCard(null, R.string.guide1_title, R.string.guide1_body),
            GuideCard(Icons.Filled.CheckCircle, R.string.guide2_title, R.string.guide2_body),
            GuideCard(Icons.Filled.ShoppingCart, R.string.guide3_title, R.string.guide3_body),
            GuideCard(Icons.Filled.EmojiEvents, R.string.guide4_title, R.string.guide4_body),
            GuideCard(Icons.Filled.Lock, R.string.guide5_title, R.string.guide5_body)
        )
    }
    val pager = rememberPagerState(pageCount = { cards.size })
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == cards.size - 1

    Column(
        Modifier.fillMaxSize().background(Palette.Cream).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onSkip) {
                Text(stringResource(R.string.skip), fontSize = 17.sp, color = Palette.InkSoft)
            }
        }
        HorizontalPager(pager, Modifier.weight(1f)) { page ->
            val card = cards[page]
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (card.icon == null) {
                    CharacterFace("bear", 150.dp)
                } else {
                    Box(
                        Modifier.size(130.dp).clip(CircleShape).background(Palette.Gold.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(card.icon, contentDescription = null, tint = Palette.Ink, modifier = Modifier.size(72.dp))
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    stringResource(card.title),
                    fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(card.body),
                    fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft,
                    textAlign = TextAlign.Center
                )
            }
        }
        Row(Modifier.padding(vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(cards.size) { index ->
                val current = index == pager.currentPage
                Box(
                    Modifier
                        .size(if (current) 12.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (current) Palette.Purple else Palette.LavenderDark)
                )
            }
        }
        BigWideButton(
            stringResource(if (last) R.string.set_up_now else R.string.next),
            Palette.Purple, Color.White
        ) {
            if (last) onSetup() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
        }
    }
}
