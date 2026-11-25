package com.example.starjar.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R
import com.example.starjar.data.AdventureStatus
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentDashboardScreen(
    vm: AppViewModel,
    onChildMode: () -> Unit,
    onOrders: () -> Unit,
    onActions: () -> Unit,
    onGoals: () -> Unit,
    onAdventure: () -> Unit,
    onStickers: () -> Unit,
    onItems: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit
) {
    BackHandler(onBack = onChildMode)
    val context = LocalContext.current
    val balanceValue by vm.balance.collectAsStateWithLifecycle()
    val requested by vm.requestedCount.collectAsStateWithLifecycle()
    val pendingActions by vm.pendingActionCount.collectAsStateWithLifecycle()
    val adventure by vm.adventure.collectAsStateWithLifecycle()
    val stickers by vm.stickers.collectAsStateWithLifecycle()
    var showCodeOffer by remember { mutableStateOf(!vm.pin.hasRecoveryCode()) }
    var newCode by remember { mutableStateOf<String?>(null) }
    var reason by remember { mutableStateOf<Int?>(null) }
    var given by remember { mutableStateOf(false) }

    LaunchedEffect(given) {
        if (given) {
            delay(1500)
            given = false
        }
    }

    val reasons = listOf(R.string.reason_shared, R.string.reason_ate, R.string.reason_tidy, R.string.reason_please)

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Lavender)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ScreenTitle(stringResource(R.string.parent_area), Modifier.weight(1f))
            Text(
                stringResource(R.string.child_mode),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Palette.LavenderDark)
                    .clickable(role = Role.Button, onClick = onChildMode)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Palette.Ink
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(stringResource(R.string.star_balance), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
                Text("${balanceValue ?: 0}", fontSize = 52.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
            }
            StarIcon(64.dp)
        }

        val backupDays = vm.daysSinceBackup()
        if (stickers.isNotEmpty() && (backupDays == null || backupDays >= 7)) {
            Text(
                if (backupDays == null) stringResource(R.string.backup_reminder_never)
                else stringResource(R.string.backup_reminder_days, backupDays),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFFE9C7))
                    .clickable(role = Role.Button, onClick = onSettings)
                    .padding(14.dp),
                fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF3A2A00)
            )
        }

        BigWideButton(
            if (given) stringResource(R.string.star_given) else stringResource(R.string.give_a_star),
            Palette.Gold, Palette.Ink,
            height = 92.dp
        ) {
            vm.award(reason?.let { context.getString(it) })
            reason = null
            given = true
        }

        Text(stringResource(R.string.quick_reasons), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            reasons.forEach { id ->
                val selected = reason == id
                Text(
                    stringResource(id),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (selected) Palette.Purple else Color.White)
                        .border(2.dp, Palette.Purple, RoundedCornerShape(24.dp))
                        .clickable(role = Role.Button) { reason = if (selected) null else id }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) Color.White else Palette.Ink
                )
            }
        }

        NavRow(Icons.Filled.ShoppingCart, stringResource(R.string.orders), requested, onOrders)
        NavRow(Icons.Filled.CheckCircle, stringResource(R.string.daily_actions), pendingActions, onActions)
        NavRow(Icons.Filled.EmojiEvents, stringResource(R.string.goals), 0, onGoals)
        NavRow(
            Icons.Filled.Explore, stringResource(R.string.adventure),
            if (adventure?.adventure?.status == AdventureStatus.COMPLETED) 1 else 0, onAdventure
        )
        NavRow(Icons.Filled.Star, stringResource(R.string.stickers), 0, onStickers)
        NavRow(Icons.Filled.ShoppingBag, stringResource(R.string.shop_items), 0, onItems)
        NavRow(Icons.Filled.History, stringResource(R.string.history), 0, onHistory)
        NavRow(Icons.Filled.Settings, stringResource(R.string.settings), 0, onSettings)
    }

    if (showCodeOffer && newCode == null) {
        AlertDialog(
            onDismissRequest = { showCodeOffer = false },
            title = { Text(stringResource(R.string.recovery_create)) },
            text = { Text(stringResource(R.string.recovery_offer)) },
            confirmButton = {
                TextButton(onClick = { newCode = vm.pin.createRecoveryCode() }) {
                    Text(stringResource(R.string.recovery_create))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCodeOffer = false }) { Text(stringResource(R.string.later)) }
            }
        )
    }
    newCode?.let { code ->
        RecoveryCodeDialog(code) {
            newCode = null
            showCodeOffer = false
        }
    }
}

@Composable
private fun NavRow(icon: ImageVector, label: String, badge: Int, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Palette.Purple, modifier = Modifier.size(28.dp))
        Text(label, Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Palette.Ink)
        if (badge > 0) {
            Text(
                "$badge",
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Palette.Purple)
                    .padding(top = 3.dp),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
