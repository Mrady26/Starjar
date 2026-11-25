package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R

private val Green = Color(0xFF2E9E4F)

/** Step-by-step setup shown after the guide and the PIN. */
@Composable
fun SetupChecklistScreen(
    vm: AppViewModel,
    onChild: () -> Unit,
    onActions: () -> Unit,
    onAdventure: () -> Unit,
    onFinish: () -> Unit
) {
    val child by vm.child.collectAsStateWithLifecycle()
    val adventure by vm.adventure.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Lavender)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenTitle(stringResource(R.string.setup_title))
        SetupRow(true, stringResource(R.string.step_pin), onClick = {})
        SetupRow(child?.name.orEmpty().isNotBlank(), stringResource(R.string.step_child), onChild)
        SetupRow(false, stringResource(R.string.step_actions), onActions)
        SetupRow(adventure != null, stringResource(R.string.step_adventure), onAdventure)
        BigWideButton(stringResource(R.string.setup_finish), Palette.Purple, Color.White, onClick = onFinish)
    }
}

@Composable
private fun SetupRow(done: Boolean, label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) Green else Palette.InkSoft,
            modifier = Modifier.size(32.dp)
        )
        Text(label, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = Palette.Ink)
    }
}
