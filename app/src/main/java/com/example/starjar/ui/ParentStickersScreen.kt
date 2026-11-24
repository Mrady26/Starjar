package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R

@Composable
fun ParentStickersScreen(vm: AppViewModel, onBack: () -> Unit) {
    val stickers by vm.stickers.collectAsStateWithLifecycle()
    var giving by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Palette.Lavender).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BackButton(onBack, background = Palette.LavenderDark)
            ScreenTitle(stringResource(R.string.stickers))
        }

        if (stickers.isEmpty()) {
            Text(
                stringResource(R.string.no_stickers),
                modifier = Modifier.padding(top = 20.dp),
                fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f).padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(stickers, key = { it.id }) { StickerTile(it) }
        }

        BigWideButton(stringResource(R.string.give_sticker), Palette.Purple, Color.White) { giving = true }
    }

    if (giving) {
        GiveStickerDialog(
            onGive = { note, icon -> vm.giveSticker(note, icon); giving = false },
            onDismiss = { giving = false }
        )
    }
}

@Composable
private fun GiveStickerDialog(onGive: (String, String) -> Unit, onDismiss: () -> Unit) {
    var note by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf(StickerIcons.keys.first()) }
    val fallback = stringResource(R.string.special_sticker)

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .padding(16.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.give_sticker), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
            StickerPicture(icon, 88.dp)
            OutlinedTextField(
                value = note, onValueChange = { note = it.take(40) },
                label = { Text(stringResource(R.string.sticker_note)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StickerIcons.forEach { (key, vector) ->
                    val selected = key == icon
                    Icon(
                        vector,
                        contentDescription = null,
                        tint = Palette.Ink,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Palette.LavenderDark else Color.White)
                            .border(2.dp, if (selected) Palette.Purple else Palette.LavenderDark, RoundedCornerShape(14.dp))
                            .clickable { icon = key }
                            .padding(10.dp)
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), fontSize = 17.sp) }
                TextButton(onClick = { onGive(note.ifBlank { fallback }, icon) }) {
                    Text(stringResource(R.string.give_sticker), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
