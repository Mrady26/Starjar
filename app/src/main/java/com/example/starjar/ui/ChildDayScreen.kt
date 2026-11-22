package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R
import com.example.starjar.data.CompletionStatus
import com.example.starjar.data.DailyAction

private val Green = Color(0xFF2E9E4F)

@Composable
fun ChildDayScreen(vm: AppViewModel, onBack: () -> Unit) {
    val balanceValue by vm.balance.collectAsStateWithLifecycle()
    val actions by vm.actions.collectAsStateWithLifecycle()
    val done by vm.todayCompletions.collectAsStateWithLifecycle()
    val goals by vm.goals.collectAsStateWithLifecycle()
    val speak = rememberSpeaker()

    Column(Modifier.fillMaxSize().background(Palette.Cream).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BackButton(onBack)
            BalancePill(balanceValue ?: 0)
        }
        ScreenTitle(stringResource(R.string.my_day), Modifier.padding(vertical = 12.dp))

        if (actions.isEmpty()) {
            Text(
                stringResource(R.string.no_actions),
                fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items(actions, key = { it.id }) { action ->
                val status = done.firstOrNull { it.actionId == action.id }?.status
                ActionCard(action, status, speak) { vm.childMarkDone(action) }
            }
            if (goals.isNotEmpty()) {
                item(key = "goals-title") {
                    Text(
                        stringResource(R.string.my_goals),
                        modifier = Modifier.padding(top = 10.dp),
                        fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink
                    )
                }
                items(goals, key = { "g${it.goal.id}" }) { GoalCard(it) }
            }
        }
    }
}

@Composable
private fun ActionCard(
    action: DailyAction,
    status: CompletionStatus?,
    speak: (String) -> Unit,
    onDone: () -> Unit
) {
    val name = action.localName()
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(if (status == CompletionStatus.APPROVED) Color(0xFFE3F5DC) else Color.White)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            Modifier.weight(1f).clickable { speak(name) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ActionPicture(action.iconKey)
            Column {
                Text(name, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
                PriceRow(action.stars)
            }
        }
        when (status) {
            null -> Button(
                onClick = onDone,
                modifier = Modifier.height(64.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Gold, contentColor = Palette.Ink)
            ) { Text(stringResource(R.string.done_button), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold) }

            CompletionStatus.PENDING -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Filled.HourglassEmpty,
                    contentDescription = stringResource(R.string.waiting_parent),
                    tint = Palette.InkSoft,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    stringResource(R.string.waiting_parent),
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft,
                    textAlign = TextAlign.Center, modifier = Modifier.width(88.dp)
                )
            }

            CompletionStatus.APPROVED -> Icon(
                Icons.Filled.CheckCircle,
                contentDescription = stringResource(R.string.done_today),
                tint = Green,
                modifier = Modifier.size(52.dp)
            )
        }
    }
}
