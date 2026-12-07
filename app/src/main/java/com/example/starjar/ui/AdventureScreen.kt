package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R
import com.example.starjar.data.AdventureStatus

@Composable
fun AdventureScreen(vm: AppViewModel, onBack: () -> Unit) {
    val view by vm.adventure.collectAsStateWithLifecycle()
    val speak = rememberSpeaker()
    val current = view

    Column(Modifier.fillMaxSize().background(Palette.Cream).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BackButton(onBack)
            ScreenTitle(stringResource(R.string.adventure))
        }
        when {
            current == null -> Column(
                Modifier.fillMaxWidth().padding(top = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CharacterFace("bear", 120.dp)
                Text(
                    stringResource(R.string.adventure_none),
                    fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft,
                    textAlign = TextAlign.Center
                )
            }

            current.adventure.chosenOptionId == null -> ChooseTreasure(current, speak) { optionId, character ->
                vm.chooseTreasure(current.adventure.id, optionId, character)
            }

            else -> AdventureProgressView(current, vm)
        }
    }
}

@Composable
private fun AdventureProgressView(view: AdventureView, vm: AppViewModel) {
    val chosen = view.options.firstOrNull { it.id == view.adventure.chosenOptionId }
    val found = view.adventure.status != AdventureStatus.ACTIVE
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (chosen != null) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TreasurePicture(chosen.iconKey, 64.dp)
                Column {
                    Text(stringResource(R.string.your_treasure), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
                    Text(chosen.localName(), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
                }
            }
        }
        if (found) {
            Text(
                stringResource(R.string.treasure_found_msg),
                modifier = Modifier.fillMaxWidth(),
                fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink,
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                stringResource(R.string.adventure_progress, view.shown, view.adventure.lengthStars),
                modifier = Modifier.fillMaxWidth(),
                fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft,
                textAlign = TextAlign.Center
            )
        }
        AdventurePath(
            length = view.adventure.lengthStars,
            progress = view.progress,
            characterKey = view.adventure.characterKey,
            initialPrevious = vm.lastSeenProgress ?: view.progress,
            onSeen = { vm.lastSeenProgress = it },
            canMoveBear = true
        )
    }
}

@Composable
private fun ChooseTreasure(view: AdventureView, speak: (String) -> Unit, onChoose: (Long, String) -> Unit) {
    var optionId by remember { mutableStateOf<Long?>(null) }
    var character by remember { mutableStateOf<String?>(null) }
    val shape = RoundedCornerShape(20.dp)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(stringResource(R.string.pick_treasure), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            view.options.forEach { option ->
                val name = option.localName()
                val selected = optionId == option.id
                Column(
                    Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(Color.White)
                        .border(if (selected) 4.dp else 1.dp, if (selected) Palette.Purple else Palette.LavenderDark, shape)
                        .clickable { optionId = option.id; speak(name) }
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TreasurePicture(option.iconKey, 72.dp)
                    Text(name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Palette.Ink, textAlign = TextAlign.Center)
                }
            }
        }

        Text(stringResource(R.string.pick_friend), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CharacterKeys.forEach { key ->
                val selected = character == key
                Column(
                    Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(Color.White)
                        .border(if (selected) 4.dp else 1.dp, if (selected) Palette.Purple else Palette.LavenderDark, shape)
                        .clickable { character = key }
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) { CharacterFace(key, 88.dp) }
            }
        }

        val chosenOption = optionId
        val chosenCharacter = character
        BigWideButton(
            stringResource(R.string.lets_go),
            Palette.Gold, Palette.Ink,
            enabled = chosenOption != null && chosenCharacter != null
        ) {
            if (chosenOption != null && chosenCharacter != null) onChoose(chosenOption, chosenCharacter)
        }
    }
}
