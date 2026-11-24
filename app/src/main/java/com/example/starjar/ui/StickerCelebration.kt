package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.starjar.R
import com.example.starjar.data.Sticker

/** Full-screen celebration with confetti and a chime for a newly earned sticker. */
@Composable
fun StickerCelebration(sticker: Sticker, onDone: () -> Unit) {
    LaunchedEffect(sticker.id) { playChime() }
    Dialog(onDismissRequest = onDone, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Confetti(Modifier.fillMaxSize())
            Column(
                Modifier
                    .padding(32.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    stringResource(R.string.new_sticker),
                    fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink
                )
                StickerPicture(sticker.iconKey, 120.dp)
                Text(
                    sticker.localName(),
                    fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Palette.Ink,
                    textAlign = TextAlign.Center
                )
                BigWideButton(stringResource(R.string.ok), Palette.Gold, Palette.Ink, onClick = onDone)
            }
        }
    }
}
