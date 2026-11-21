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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.starjar.data.CompletionStatus
import com.example.starjar.data.CompletionWithAction
import com.example.starjar.data.DailyAction

private val Green = Color(0xFF2E9E4F)

@Composable
fun ParentActionsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val actions by vm.actions.collectAsStateWithLifecycle()
    val pending by vm.pendingActions.collectAsStateWithLifecycle()
    val done by vm.todayCompletions.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<DailyAction?>(null) }
    var deleting by remember { mutableStateOf<DailyAction?>(null) }

    Column(Modifier.fillMaxSize().background(Palette.Lavender).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BackButton(onBack, background = Palette.LavenderDark)
            ScreenTitle(stringResource(R.string.daily_actions))
        }

        LazyColumn(
            Modifier.weight(1f).padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (pending.isNotEmpty()) {
                item(key = "pending-title") { SectionTitle(stringResource(R.string.to_approve)) }
                items(pending, key = { "p${it.completion.id}" }) { p ->
                    PendingCard(
                        p,
                        onApprove = { vm.approveCompletion(p) },
                        onNotYet = { vm.rejectCompletion(p.completion.id) }
                    )
                }
                item(key = "today-title") { SectionTitle(stringResource(R.string.today)) }
            }
            if (actions.isEmpty()) {
                item(key = "empty") { SectionTitle(stringResource(R.string.no_actions)) }
            }
            items(actions, key = { "a${it.id}" }) { action ->
                val status = done.firstOrNull { it.actionId == action.id }?.status
                ActionRow(action, status, onTick = { vm.parentTick(action) }, onEdit = { editing = action })
            }
        }

        BigWideButton(stringResource(R.string.add_action), Palette.Purple, Color.White) {
            editing = DailyAction(nameEn = "", nameAr = "", iconKey = ActionIcons.keys.first(), stars = 1)
        }
    }

    editing?.let { action ->
        ActionEditor(
            initial = action,
            onSave = { vm.saveAction(it); editing = null },
            onDelete = { deleting = action; editing = null },
            onDismiss = { editing = null }
        )
    }

    deleting?.let { action ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(action.localName()) },
            text = { Text(stringResource(R.string.delete_action_question)) },
            confirmButton = {
                TextButton(onClick = { vm.archiveAction(action.id); deleting = null }) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Palette.InkSoft
    )
}

@Composable
private fun PendingCard(p: CompletionWithAction, onApprove: () -> Unit, onNotYet: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionPicture(p.action.iconKey, boxSize = 56.dp)
            Column(Modifier.weight(1f)) {
                Text(p.action.localName(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
                PriceRow(p.action.stars)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onNotYet,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text(stringResource(R.string.not_yet), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink) }
            Button(
                onClick = onApprove,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Purple, contentColor = Color.White)
            ) { Text(stringResource(R.string.approve), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold) }
        }
    }
}

@Composable
private fun ActionRow(
    action: DailyAction,
    status: CompletionStatus?,
    onTick: () -> Unit,
    onEdit: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            Modifier.weight(1f).clickable(onClick = onEdit),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionPicture(action.iconKey, boxSize = 56.dp)
            Column {
                Text(action.localName(), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
                PriceRow(action.stars)
            }
        }
        if (status == CompletionStatus.APPROVED) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = stringResource(R.string.done_today),
                tint = Green,
                modifier = Modifier.size(44.dp)
            )
        } else {
            RoundIconButton(
                Icons.Filled.Check,
                stringResource(R.string.mark_done),
                onClick = onTick,
                background = Palette.Gold
            )
        }
    }
}

@Composable
private fun ActionEditor(
    initial: DailyAction,
    onSave: (DailyAction) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var nameEn by remember { mutableStateOf(initial.nameEn) }
    var nameAr by remember { mutableStateOf(initial.nameAr) }
    var stars by remember { mutableIntStateOf(initial.stars) }
    var iconKey by remember { mutableStateOf(initial.iconKey) }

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
            Text(
                stringResource(if (initial.id == 0L) R.string.add_action else R.string.edit_action),
                fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink
            )
            ActionPicture(iconKey, boxSize = 88.dp)
            OutlinedTextField(
                value = nameEn, onValueChange = { nameEn = it },
                label = { Text(stringResource(R.string.name_en)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nameAr, onValueChange = { nameAr = it },
                label = { Text(stringResource(R.string.name_ar)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )

            Text(stringResource(R.string.action_stars), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                RoundIconButton(
                    Icons.Filled.Remove, stringResource(R.string.minus),
                    onClick = { stars = (stars - 1).coerceAtLeast(1) }, background = Palette.LavenderDark
                )
                PriceRow(stars, big = true)
                RoundIconButton(
                    Icons.Filled.Add, stringResource(R.string.plus),
                    onClick = { stars = (stars + 1).coerceAtMost(5) }, background = Palette.LavenderDark
                )
            }

            Text(stringResource(R.string.choose_picture), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActionIcons.forEach { (key, icon) ->
                    val selected = key == iconKey
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = Palette.Ink,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Palette.LavenderDark else Color.White)
                            .border(2.dp, if (selected) Palette.Purple else Palette.LavenderDark, RoundedCornerShape(14.dp))
                            .clickable { iconKey = key }
                            .padding(10.dp)
                    )
                }
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (initial.id != 0L) {
                    TextButton(onClick = onDelete) {
                        Text(stringResource(R.string.delete), fontSize = 17.sp, color = Color(0xFFB3261E))
                    }
                }
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), fontSize = 17.sp) }
                    TextButton(
                        enabled = nameEn.isNotBlank() || nameAr.isNotBlank(),
                        onClick = {
                            onSave(
                                initial.copy(
                                    nameEn = nameEn.trim(), nameAr = nameAr.trim(),
                                    stars = stars.coerceIn(1, 5), iconKey = iconKey
                                )
                            )
                        }
                    ) { Text(stringResource(R.string.save), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
    }
}
