package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxWidth
import com.example.starjar.R
import kotlinx.coroutines.delay

/** Shows a recovery code once. The parent must tap the button, so it can't be dismissed by accident. */
@Composable
fun RecoveryCodeDialog(code: String, onDone: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(stringResource(R.string.recovery_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(stringResource(R.string.recovery_body))
                Text(
                    code.chunked(4).joinToString(" "),
                    fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Purple
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDone) { Text(stringResource(R.string.recovery_written)) }
        }
    )
}

/** "Forgot PIN?": enter the recovery code and choose a new PIN. */
@Composable
fun ForgotPin(vm: AppViewModel, onCancel: () -> Unit, onDone: () -> Unit) {
    val store = vm.pin
    var code by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<Int?>(null) }
    var locked by remember { mutableIntStateOf(store.lockRemainingSeconds()) }

    LaunchedEffect(locked > 0) {
        while (locked > 0) {
            delay(1000)
            locked = store.lockRemainingSeconds()
        }
    }

    Column(
        Modifier.fillMaxSize().background(Palette.Lavender).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row { BackButton(onCancel, background = Palette.LavenderDark) }
        ScreenTitle(stringResource(R.string.forgot_pin))

        if (!store.hasRecoveryCode()) {
            Text(
                stringResource(R.string.recovery_none),
                fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Palette.Ink
            )
        } else {
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.filter(Char::isDigit).take(8) },
                label = { Text(stringResource(R.string.recovery_enter)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = newPin,
                onValueChange = { newPin = it.filter(Char::isDigit).take(4) },
                label = { Text(stringResource(R.string.recovery_new_pin)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )
            val message = when {
                locked > 0 -> stringResource(R.string.locked_try_later, locked)
                error != null -> stringResource(error!!)
                else -> ""
            }
            Text(message, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.Ink)
            BigWideButton(
                stringResource(R.string.save), Palette.Purple, Color.White,
                enabled = code.length == 8 && newPin.length == 4 && locked == 0
            ) {
                if (store.resetPinWithCode(code, newPin)) {
                    onDone()
                } else {
                    locked = store.lockRemainingSeconds()
                    error = if (locked > 0) null else R.string.recovery_wrong
                }
            }
        }
    }
}
