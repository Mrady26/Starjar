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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R
import com.example.starjar.data.AdventureStatus
import com.example.starjar.data.TreasureOption

private data class Draft(val en: String = "", val ar: String = "", val icon: String = ItemIcons.keys.first())

@Composable
fun ParentAdventureScreen(vm: AppViewModel, onBack: () -> Unit) {
    val view by vm.adventure.collectAsStateWithLifecycle()
    val current = view

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Lavender)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BackButton(onBack, background = Palette.LavenderDark)
            ScreenTitle(stringResource(R.string.adventure))
        }
        if (current == null) {
            StartForm { length, options -> vm.startAdventure(length, options) }
        } else {
            StatusCard(current, vm)
        }
    }
}

@Composable
private fun StartForm(onStart: (Int, List<TreasureOption>) -> Unit) {
    var length by remember { mutableIntStateOf(15) }
    val drafts = remember { mutableStateListOf(Draft(), Draft()) }
    val valid = drafts.count { it.en.isNotBlank() || it.ar.isNotBlank() } >= 2

    Text(stringResource(R.string.adventure_length), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
    Stepper(length, 3, 60) { length = it }

    Text(stringResource(R.string.treasure_options), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
    drafts.forEachIndexed { index, draft ->
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TreasurePicture(draft.icon, 48.dp)
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                    if (drafts.size > 2) {
                        RoundIconButton(
                            Icons.Filled.Close, stringResource(R.string.remove),
                            onClick = { drafts.removeAt(index) }, background = Palette.LavenderDark
                        )
                    }
                }
            }
            OutlinedTextField(
                value = draft.en, onValueChange = { drafts[index] = draft.copy(en = it) },
                label = { Text(stringResource(R.string.name_en)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = draft.ar, onValueChange = { drafts[index] = draft.copy(ar = it) },
                label = { Text(stringResource(R.string.name_ar)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ItemIcons.forEach { (key, icon) ->
                    val selected = key == draft.icon
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = Palette.Ink,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Palette.LavenderDark else Color.White)
                            .border(2.dp, if (selected) Palette.Purple else Palette.LavenderDark, RoundedCornerShape(14.dp))
                            .clickable { drafts[index] = draft.copy(icon = key) }
                            .padding(10.dp)
                    )
                }
            }
        }
    }
    if (drafts.size < 3) {
        OutlinedButton(
            onClick = { drafts.add(Draft()) },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text(stringResource(R.string.add_treasure), fontSize = 17.sp, color = Palette.Ink) }
    }
    BigWideButton(stringResource(R.string.start_adventure), Palette.Purple, Color.White, enabled = valid) {
        onStart(
            length,
            drafts
                .filter { it.en.isNotBlank() || it.ar.isNotBlank() }
                .map {
                    TreasureOption(adventureId = 0, titleEn = it.en.trim(), titleAr = it.ar.trim(), iconKey = it.icon)
                }
        )
    }
}

@Composable
private fun StatusCard(view: AdventureView, vm: AppViewModel) {
    val adventure = view.adventure
    val chosen = view.options.firstOrNull { it.id == adventure.chosenOptionId }
    val length = adventure.lengthStars
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            CharacterFace(adventure.characterKey, 64.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    stringResource(R.string.adventure_progress, view.shown, length),
                    fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink
                )
                LinearProgressIndicator(
                    progress = { if (length <= 0) 1f else view.shown.toFloat() / length },
                    modifier = Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)),
                    color = Palette.Gold,
                    trackColor = Palette.Track
                )
            }
        }

        if (chosen != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TreasurePicture(chosen.iconKey, 52.dp)
                Column {
                    Text(stringResource(R.string.your_treasure), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
                    Text(chosen.localName(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
                }
            }
        } else {
            Text(stringResource(R.string.waiting_child_choose), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
            Text(stringResource(R.string.choose_for_child), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                view.options.forEach { option ->
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(Palette.LavenderDark)
                            .clickable { vm.chooseTreasure(adventure.id, option.id, adventure.characterKey) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TreasurePicture(option.iconKey, 32.dp)
                        Text(option.localName(), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.Ink)
                    }
                }
            }
        }

        if (adventure.status == AdventureStatus.COMPLETED) {
            Text(
                stringResource(R.string.adventure_done_parent),
                fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Palette.Ink
            )
            BigWideButton(stringResource(R.string.treasure_given), Palette.Gold, Palette.Ink) {
                vm.deliverTreasure(adventure.id)
            }
        }
    }
}
