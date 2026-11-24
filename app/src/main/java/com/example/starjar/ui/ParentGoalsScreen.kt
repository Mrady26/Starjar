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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R
import com.example.starjar.data.DailyAction
import com.example.starjar.data.Goal
import com.example.starjar.data.todayNumber

@Composable
fun ParentGoalsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val goals by vm.goals.collectAsStateWithLifecycle()
    val actions by vm.actions.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<Goal?>(null) }
    var deleting by remember { mutableStateOf<Goal?>(null) }

    Column(Modifier.fillMaxSize().background(Palette.Lavender).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BackButton(onBack, background = Palette.LavenderDark)
            ScreenTitle(stringResource(R.string.goals))
        }

        LazyColumn(
            Modifier.weight(1f).padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (goals.isEmpty()) {
                item(key = "empty") {
                    Text(
                        stringResource(R.string.no_goals),
                        fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft
                    )
                }
            }
            items(goals, key = { "g${it.goal.id}" }) { gp ->
                GoalCard(gp, Modifier.clickable { editing = gp.goal }) {
                    if (gp.goal.actionId == null) {
                        RoundIconButton(
                            Icons.Filled.Add,
                            stringResource(R.string.add_one),
                            onClick = { vm.addManualProgress(gp.goal.id) },
                            background = Palette.Gold
                        )
                    }
                }
            }
        }

        BigWideButton(stringResource(R.string.add_goal), Palette.Purple, Color.White) {
            editing = Goal(
                titleEn = "", titleAr = "", iconKey = ActionIcons.keys.first(),
                targetCount = 7, rewardStars = 3, actionId = null, startDay = todayNumber()
            )
        }
    }

    editing?.let { goal ->
        GoalEditor(
            initial = goal,
            actions = actions,
            onSave = { vm.saveGoal(it); editing = null },
            onDelete = { deleting = goal; editing = null },
            onDismiss = { editing = null }
        )
    }

    deleting?.let { goal ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(goal.localTitle()) },
            text = { Text(stringResource(R.string.delete_goal_question)) },
            confirmButton = {
                TextButton(onClick = { vm.archiveGoal(goal.id); deleting = null }) {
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
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (selected) Palette.Purple else Color.White)
            .border(2.dp, Palette.Purple, RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (selected) Color.White else Palette.Ink
    )
}

@Composable
internal fun Stepper(value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        RoundIconButton(
            Icons.Filled.Remove, stringResource(R.string.minus),
            onClick = { onChange((value - 1).coerceAtLeast(min)) }, background = Palette.LavenderDark
        )
        Text("$value", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
        RoundIconButton(
            Icons.Filled.Add, stringResource(R.string.plus),
            onClick = { onChange((value + 1).coerceAtMost(max)) }, background = Palette.LavenderDark
        )
    }
}

@Composable
private fun GoalEditor(
    initial: Goal,
    actions: List<DailyAction>,
    onSave: (Goal) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var titleEn by remember { mutableStateOf(initial.titleEn) }
    var titleAr by remember { mutableStateOf(initial.titleAr) }
    var target by remember { mutableIntStateOf(initial.targetCount) }
    var reward by remember { mutableIntStateOf(initial.rewardStars) }
    var linked by remember { mutableStateOf(initial.actionId) }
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
                stringResource(if (initial.id == 0L) R.string.add_goal else R.string.edit_goal),
                fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink
            )
            ActionPicture(iconKey, boxSize = 80.dp)
            OutlinedTextField(
                value = titleEn, onValueChange = { titleEn = it },
                label = { Text(stringResource(R.string.name_en)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = titleAr, onValueChange = { titleAr = it },
                label = { Text(stringResource(R.string.name_ar)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )

            Text(stringResource(R.string.goal_target), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
            Stepper(target, 1, 60) { target = it }

            Text(stringResource(R.string.goal_reward), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
            Stepper(reward, 1, 30) { reward = it }

            Text(stringResource(R.string.goal_link), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChoiceChip(stringResource(R.string.goal_manual), linked == null) { linked = null }
                actions.forEach { action ->
                    ChoiceChip(action.localName(), linked == action.id) { linked = action.id }
                }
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
                        enabled = titleEn.isNotBlank() || titleAr.isNotBlank(),
                        onClick = {
                            onSave(
                                initial.copy(
                                    titleEn = titleEn.trim(), titleAr = titleAr.trim(),
                                    targetCount = target, rewardStars = reward,
                                    actionId = linked, iconKey = iconKey
                                )
                            )
                        }
                    ) { Text(stringResource(R.string.save), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
    }
}
