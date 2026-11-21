package com.example.starjar.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.starjar.R
import com.example.starjar.data.ImageType
import com.example.starjar.data.PhotoStore
import com.example.starjar.data.ShopItem
import kotlinx.coroutines.launch

@Composable
fun ItemsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val list by vm.shopItems.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<ShopItem?>(null) }
    var deleting by remember { mutableStateOf<ShopItem?>(null) }

    Column(Modifier.fillMaxSize().background(Palette.Lavender).padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BackButton(onBack, background = Palette.LavenderDark)
            ScreenTitle(stringResource(R.string.shop_items))
        }

        LazyColumn(
            Modifier.weight(1f).padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(list, key = { it.id }) { item ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ItemPicture(item, Modifier.size(60.dp), iconSize = 34.dp)
                    Column(Modifier.weight(1f)) {
                        Text(item.localName(), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
                        PriceRow(item.starPrice)
                    }
                    RoundIconButton(
                        Icons.Filled.Edit, stringResource(R.string.edit),
                        onClick = { editing = item }, background = Palette.LavenderDark
                    )
                    RoundIconButton(
                        Icons.Filled.Delete, stringResource(R.string.delete),
                        onClick = { deleting = item }, background = Palette.LavenderDark
                    )
                }
            }
        }

        BigWideButton(stringResource(R.string.add_item), Palette.Purple, Color.White) {
            editing = ShopItem(
                nameEn = "", nameAr = "", starPrice = 1,
                imageType = ImageType.ICON, imageRef = ItemIcons.keys.first()
            )
        }
    }

    editing?.let { item ->
        ItemEditor(
            initial = item,
            onSave = { vm.saveItem(it); editing = null },
            onDismiss = { editing = null }
        )
    }

    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(item.localName()) },
            text = { Text(stringResource(R.string.delete_item_question)) },
            confirmButton = {
                TextButton(onClick = { vm.archiveItem(item.id); deleting = null }) {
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
private fun ItemEditor(initial: ShopItem, onSave: (ShopItem) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var nameEn by remember { mutableStateOf(initial.nameEn) }
    var nameAr by remember { mutableStateOf(initial.nameAr) }
    var price by remember { mutableIntStateOf(initial.starPrice) }
    var type by remember { mutableStateOf(initial.imageType) }
    var ref by remember { mutableStateOf(initial.imageRef) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                PhotoStore.copyIntoApp(context, uri)?.let { path ->
                    type = ImageType.GALLERY
                    ref = path
                }
            }
        }
    }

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
                stringResource(if (initial.id == 0L) R.string.add_item else R.string.edit_item),
                fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink
            )
            ItemPicture(
                initial.copy(imageType = type, imageRef = ref),
                Modifier.size(120.dp), iconSize = 70.dp
            )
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

            Text(stringResource(R.string.price_stars), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                RoundIconButton(
                    Icons.Filled.Remove, stringResource(R.string.minus),
                    onClick = { price = (price - 1).coerceAtLeast(1) }, background = Palette.LavenderDark
                )
                PriceRow(price, big = true)
                RoundIconButton(
                    Icons.Filled.Add, stringResource(R.string.plus),
                    onClick = { price = (price + 1).coerceAtMost(99) }, background = Palette.LavenderDark
                )
            }

            Text(stringResource(R.string.choose_picture), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft)
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ItemIcons.forEach { (key, icon) ->
                    val selected = type == ImageType.ICON && ref == key
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = Palette.Ink,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Palette.LavenderDark else Color.White)
                            .border(2.dp, if (selected) Palette.Purple else Palette.LavenderDark, RoundedCornerShape(14.dp))
                            .clickable { type = ImageType.ICON; ref = key }
                            .padding(10.dp)
                    )
                }
            }
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(stringResource(R.string.pick_photo), fontSize = 17.sp, color = Palette.Ink) }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), fontSize = 17.sp) }
                TextButton(
                    enabled = nameEn.isNotBlank() || nameAr.isNotBlank(),
                    onClick = {
                        onSave(
                            initial.copy(
                                nameEn = nameEn.trim(), nameAr = nameAr.trim(),
                                starPrice = price.coerceIn(1, 99),
                                imageType = type, imageRef = ref
                            )
                        )
                    }
                ) { Text(stringResource(R.string.save), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold) }
            }
        }
    }
}
