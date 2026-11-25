package com.example.starjar.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import com.example.starjar.data.RestoreResult
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.starjar.data.PhotoStore
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R

@Composable
fun SettingsScreen(vm: AppViewModel, onBack: () -> Unit, onShowGuide: () -> Unit) {
    val child by vm.child.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var showPinDialog by remember { mutableStateOf(false) }
    val language = LocalConfiguration.current.locales[0].language
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch { PhotoStore.copyIntoApp(context, uri)?.let { vm.setChildPhoto(it) } }
        }
    }

    LaunchedEffect(child?.id) { name = child?.name.orEmpty() }

    var message by remember { mutableStateOf<Int?>(null) }
    var pendingRestore by remember { mutableStateOf<Uri?>(null) }
    var newCode by remember { mutableStateOf<String?>(null) }
    val restorePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pendingRestore = uri
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Lavender)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BackButton(onBack, background = Palette.LavenderDark)
            ScreenTitle(stringResource(R.string.settings))
        }

        Text(stringResource(R.string.child_photo), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ChildAvatar(child?.photoPath, 88.dp)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Palette.Purple, contentColor = Color.White)
                ) { Text(stringResource(R.string.change_photo), fontWeight = FontWeight.ExtraBold) }
                if (child?.photoPath != null) {
                    OutlinedButton(onClick = { vm.setChildPhoto(null) }, shape = RoundedCornerShape(16.dp)) {
                        Text(stringResource(R.string.remove_photo), color = Palette.Ink)
                    }
                }
            }
        }

        Text(stringResource(R.string.child_name), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(30) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { vm.renameChild(name.trim()) },
                modifier = Modifier.height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Purple, contentColor = Color.White)
            ) { Text(stringResource(R.string.save), fontWeight = FontWeight.ExtraBold) }
        }

        Text(stringResource(R.string.language), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LanguageButton("English", language != "ar", Modifier.weight(1f)) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
            }
            LanguageButton("العربية", language == "ar", Modifier.weight(1f)) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ar"))
            }
        }

        Text(stringResource(R.string.backup_title), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { scope.launch { message = shareBackup(context, vm) } },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Purple, contentColor = Color.White)
            ) { Text(stringResource(R.string.backup_now), fontWeight = FontWeight.ExtraBold) }
            OutlinedButton(
                onClick = { restorePicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text(stringResource(R.string.restore_from_file), fontWeight = FontWeight.Bold, color = Palette.Ink) }
        }
        message?.let {
            Text(stringResource(it), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.Ink)
        }

        OutlinedButton(
            onClick = { showPinDialog = true },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) { Text(stringResource(R.string.change_pin), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Palette.Ink) }
        OutlinedButton(
            onClick = { newCode = vm.pin.createRecoveryCode() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) { Text(stringResource(R.string.new_recovery_code), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Palette.Ink) }
        OutlinedButton(
            onClick = onShowGuide,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) { Text(stringResource(R.string.show_guide), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Palette.Ink) }
    }

    pendingRestore?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text(stringResource(R.string.restore_confirm_title)) },
            text = { Text(stringResource(R.string.restore_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingRestore = null
                    scope.launch {
                        val result = context.contentResolver.openInputStream(uri)?.use { vm.backup.restore(it) }
                            ?: RestoreResult.INVALID
                        message = when (result) {
                            RestoreResult.OK -> R.string.restore_ok
                            RestoreResult.TOO_NEW -> R.string.restore_too_new
                            RestoreResult.INVALID -> R.string.restore_fail
                        }
                    }
                }) { Text(stringResource(R.string.restore_from_file)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
    newCode?.let { code -> RecoveryCodeDialog(code) { newCode = null } }

    if (showPinDialog) {
        var newPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text(stringResource(R.string.change_pin)) },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter(Char::isDigit).take(4) },
                    label = { Text(stringResource(R.string.new_pin)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newPin.length == 4,
                    onClick = { vm.pin.setPin(newPin); showPinDialog = false }
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}

@Composable
private fun LanguageButton(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Palette.Purple else Color.White,
            contentColor = if (selected) Color.White else Palette.Ink
        )
    ) { Text(label, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold) }
}
