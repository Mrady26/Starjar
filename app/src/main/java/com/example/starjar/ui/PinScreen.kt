package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.starjar.R
import kotlinx.coroutines.delay

@Composable
fun PinScreen(vm: AppViewModel, onBack: () -> Unit, onSuccess: () -> Unit) {
    val store = vm.pin
    val setupMode = remember { !store.hasPin() }
    var entry by remember { mutableStateOf("") }
    var first by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<Int?>(null) }
    var locked by remember { mutableIntStateOf(store.lockRemainingSeconds()) }
    var recoveryCode by remember { mutableStateOf<String?>(null) }
    var forgot by remember { mutableStateOf(false) }

    LaunchedEffect(locked > 0) {
        while (locked > 0) {
            delay(1000)
            locked = store.lockRemainingSeconds()
        }
    }

    fun submit(pin: String) {
        if (setupMode) {
            val firstPin = first
            when {
                firstPin == null -> { first = pin; entry = ""; error = null }
                firstPin == pin -> { store.setPin(pin); recoveryCode = store.createRecoveryCode() }
                else -> { first = null; entry = ""; error = R.string.pin_mismatch }
            }
        } else if (store.verify(pin)) {
            vm.unlock()
            onSuccess()
        } else {
            entry = ""
            locked = store.lockRemainingSeconds()
            error = if (locked > 0) null else R.string.wrong_pin
        }
    }

    fun press(digit: String) {
        if (locked > 0 || entry.length >= 4) return
        val next = entry + digit
        entry = next
        if (next.length == 4) submit(next)
    }

    recoveryCode?.let { code ->
        RecoveryCodeDialog(code) {
            recoveryCode = null
            vm.unlock()
            onSuccess()
        }
    }
    if (forgot) {
        ForgotPin(vm, onCancel = { forgot = false }, onDone = { vm.unlock(); onSuccess() })
        return
    }

    val prompt = when {
        !setupMode -> R.string.enter_pin
        first == null -> R.string.set_pin
        else -> R.string.confirm_pin
    }

    Column(
        Modifier.fillMaxSize().background(Palette.Lavender).padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BackButton(onBack, background = Palette.LavenderDark)
            if (!setupMode) {
                androidx.compose.material3.TextButton(onClick = { forgot = true }) {
                    Text(stringResource(R.string.forgot_pin), fontSize = 17.sp, color = Palette.Purple)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Icon(Icons.Filled.Lock, contentDescription = null, tint = Palette.Purple, modifier = Modifier.size(56.dp))
        Text(
            stringResource(R.string.parent_only),
            fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink
        )
        Text(
            stringResource(prompt),
            fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft,
            textAlign = TextAlign.Center
        )

        Row(Modifier.padding(vertical = 24.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            for (i in 0 until 4) {
                Box(
                    Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (i < entry.length) Palette.Purple else Color.White)
                )
            }
        }

        val message = when {
            locked > 0 -> stringResource(R.string.locked_try_later, locked)
            error != null -> stringResource(error!!)
            else -> ""
        }
        Text(
            message,
            fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Palette.Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.height(48.dp)
        )

        // The number pad is always laid out left-to-right, like a phone keypad.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                for (row in listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))) {
                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        row.forEach { digit -> PinKey(enabled = locked == 0, onClick = { press(digit) }) { KeyLabel(digit) } }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    Spacer(Modifier.size(80.dp))
                    PinKey(enabled = locked == 0, onClick = { press("0") }) { KeyLabel("0") }
                    PinKey(
                        enabled = entry.isNotEmpty(),
                        onClick = { entry = entry.dropLast(1) },
                        background = Palette.LavenderDark
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = stringResource(R.string.delete_digit),
                            tint = Palette.Ink
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyLabel(text: String) {
    Text(text, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
}

@Composable
private fun PinKey(
    enabled: Boolean,
    onClick: () -> Unit,
    background: Color = Color.White,
    content: @Composable () -> Unit
) {
    Box(
        Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(if (enabled) background else background.copy(alpha = 0.5f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}
