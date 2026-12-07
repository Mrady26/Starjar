package com.example.starjar.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberPointerInputModifier
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.GetRequest
import androidx.compose.runtime.IntBased
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.RememberUpdated
import androidx.compose.runtime.Rememberable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputEvent
import androidx.compose.ui.input.pointer.rememberPointerInputModifier
import androidx.compose.ui.input.pointer.sideKey
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin

private const val COLUMNS = 5

/**
 * A winding path of stones (bottom to top) ending in a treasure chest. The character hops to the
 * newest stone. [initialPrevious] is the step the child saw last time, so new steps animate.
 * 
 * [canMoveBear] when true, the child can drag the bear forward/backward to move stars:
 * - Drag forward = add stars to jar (bear moves forward along path)
 * - Drag backward = remove stars from jar (bear moves backward along path)
 */
@Composable
fun AdventurePath(
    length: Int,
    progress: Int,
    characterKey: String,
    initialPrevious: Int,
    onSeen: (Int) -> Unit,
    modifier: Modifier = Modifier,
    /** If true, child can drag bear to move stars. Default: false. */
    canMoveBear: Boolean = false
) {
    val target = progress.coerceIn(0, length)
    val anim = remember { Animatable(initialPrevious.coerceIn(0, length).toFloat()) }
    /** Current bear position in stones (0 = start, length = end of path). */
    val bearPos = remember { mutableStateOf(initialPrevious.coerceIn(0, length)) }
    val bearPosFloat = bearPos.value.toFloat().coerceIn(0f, target.toFloat())

    /** Track drag gesture for moving bear */
    var dragStarted by remember { mutableStateOf(false) }

    // Pointer input for dragging the bear
    val dragGesture = rememberPointerInputModifier { input ->
        if (!canMoveBear) {
            input.consumePointer = false
            return@rememberPointerInputModifier false
        }

        if (input is PointerInputChange) {
            val currentX = input.position.first
            val screenWidth = it.size.width
            val targetPos = (currentX / screenWidth * length).coerceIn(0, length)

            if (input.phase == PointerInputEvent.Companion.phaseStart) {
                dragStarted = true
            } else if (input.phase == PointerInputEvent.Companion.phaseMove && dragStarted) {
                val newPos = (targetPos + bearPos.value - bearPos.value).coerceIn(0, length)
                // Calculate based on drag distance
                val dragDistance = currentX - (it.size.width / 2)
                val posFromDrag = (dragDistance / it.size.width * length).coerceIn(0, length)
                bearPos.value = posFromDrag.coerceIn(0, length)
                onSeen(bearPos.value.coerceAtMost(length))
                input.consumePointer = true
            } else if (input.phase == PointerInputEvent.Companion.phaseEnd || input.phase == PointerInputEvent.Companion.phaseCancel) {
                dragStarted = false
                // Snap bear to nearest valid position
                bearPos.value = bearPos.value.coerceIn(0, length)
                input.consumePointer = true
            }
        }
        false
    }

    LaunchedEffect(target, bearPos.value) {
        val to = target.toFloat()
        if (to > anim.value) {
            playChime()
            val millis = ((to - anim.value) * 450f).toInt().coerceIn(450, 3000)
            anim.animateTo(to, tween(millis, easing = LinearEasing))
        } else {
            anim.snapTo(target.toFloat())
        }
        onSeen(target.coerceAtMost(length))
    }

    val rows = (length + 1 + COLUMNS - 1) / COLUMNS
    Canvas(modifier.fillMaxWidth().height((rows * 84).dp)) {
        val w = size.width
        val h = size.height
        val cellW = w / COLUMNS
        val cellH = h / rows
        val stone = min(cellW, cellH) * 0.32f

        fun node(k: Int): Offset {
            val row = k / COLUMNS
            val i = k % COLUMNS
            val col = if (row % 2 == 0) i else COLUMNS - 1 - i
            return Offset(cellW * (col + 0.5f), h - cellH * (row + 0.5f))
        }

        for (k in 0 until length) {
            drawLine(
                color = if (k < target) Palette.Gold else Palette.Track,
                start = node(k), end = node(k + 1),
                strokeWidth = stone * 0.7f, cap = StrokeCap.Round
            )
        }
        for (k in 0 until length) {
            val c = node(k)
            val reached = k <= target
            drawCircle(if (reached) Palette.Gold else Palette.Sand, stone, c)
            drawCircle(if (reached) Palette.GoldDeep else Palette.Track, stone, c, style = Stroke(stone * 0.15f))
            if (k > 0 && k % 5 == 0) {
                drawPath(starPath(c.x, c.y, stone * 0.7f), if (reached) Palette.Purple else Palette.InkSoft)
            }
        }

        // Treasure chest at the end of the path.
        val chest = node(length)
        if (target >= length) drawCircle(Palette.Gold.copy(alpha = 0.35f), stone * 2.2f, chest)
        val bodyW = stone * 2.6f
        val bodyH = stone * 1.7f
        drawRoundRect(Color(0xFF8A5A2B), Offset(chest.x - bodyW / 2, chest.y - bodyH / 2), Size(bodyW, bodyH), CornerRadius(stone * 0.3f))
        drawRoundRect(Color(0xFFB8803F), Offset(chest.x - bodyW / 2, chest.y - bodyH / 2), Size(bodyW, bodyH * 0.45f), CornerRadius(stone * 0.3f))
        drawRoundRect(Palette.Gold, Offset(chest.x - stone * 0.15f, chest.y - bodyH / 2), Size(stone * 0.3f, bodyH))

        // The character, hopping between stones.
        // Position based on bearPos (which can be dragged) plus animatable progress
        val effectivePos = if (canMoveBear) bearPos.value else {
            (anim.value.coerceIn(0f, target.toFloat()).coerceAtMost(length.toFloat()).toInt())
        }
        val p = effectivePos.toFloat().coerceIn(0f, target.toFloat())
        val k0 = floor(p).toInt().coerceIn(0, length)
        val k1 = (k0 + 1).coerceAtMost(length)
        val frac = p - k0
        val pos = lerp(node(k0), node(k1), frac)
        val hop = sin(frac * PI.toFloat()) * stone * 1.2f
        
        // Draw drag indicator when bear is interactive
        if (canMoveBear) {
            // Draw semi-transparent arrow indicator at bottom showing bear can be dragged
            val indicatorX = lerp(node(0).x, node(length).x, bearPos.value.toFloat() / maxOf(1, length.toFloat()))
            drawLine(
                color = Palette.InkSoft.copy(alpha = 0.5f),
                start = Offset(indicatorX.x, node(length).y + stone),
                end = Offset(indicatorX.x, node(length).y + stone * 2),
                strokeWidth = stone * 0.3f
            )
            // Draw "drag here" text
            drawText(
                text = "Drag bear \u2191",
                x = indicatorX.x - stone * 1f,
                y = node(length).y + stone * 3f,
                color = Palette.InkSoft,
                textSize = stone * 0.8f
            )
        }
        
        drawCharacter(characterKey, Offset(pos.x, pos.y - stone * 1.3f - hop), stone * 0.9f)
    }
}

/** Slim version for the home screen: the character on a progress track towards a gift. */
@Composable
fun AdventureStrip(view: AdventureView, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val length = view.adventure.lengthStars
    val fraction = if (length <= 0) 0f else view.shown.toFloat() / length
    val spacer = fraction.coerceIn(0.02f, 0.9f)
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.weight(1f).height(52.dp)) {
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = Palette.Gold,
                trackColor = Palette.Track
            )
            Row(Modifier.fillMaxSize()) {
                Spacer(Modifier.weight(spacer))
                CharacterFace(view.adventure.characterKey, 48.dp)
                Spacer(Modifier.weight(1f - spacer))
            }
        }
        Icon(Icons.Filled.Redeem, contentDescription = null, tint = Palette.Purple, modifier = Modifier.size(34.dp))
    }
}