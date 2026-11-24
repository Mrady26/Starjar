package com.example.starjar.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

private class Piece(
    val x: Float, val delay: Float, val speed: Float,
    val size: Float, val color: Color, val spin: Float
)

private val ConfettiColors = listOf(
    Color(0xFFFFC12E), Color(0xFFFF9F7A), Color(0xFF6C4DD8), Color(0xFF2E9E4F), Color(0xFF4F7CFF), Color(0xFFFF8FAB)
)

/** A short burst of falling confetti. Plays once when it enters the screen. */
@Composable
fun Confetti(modifier: Modifier = Modifier, durationMs: Int = 2400) {
    val progress = remember { Animatable(0f) }
    val pieces = remember {
        val random = Random(7)
        List(70) {
            Piece(
                x = random.nextFloat(),
                delay = random.nextFloat() * 0.4f,
                speed = 0.7f + random.nextFloat() * 0.5f,
                size = 10f + random.nextFloat() * 12f,
                color = ConfettiColors[random.nextInt(ConfettiColors.size)],
                spin = random.nextFloat() * 360f
            )
        }
    }
    LaunchedEffect(Unit) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMs, easing = LinearEasing))
    }
    Canvas(modifier) {
        val t = progress.value
        for (p in pieces) {
            val local = ((t - p.delay) / (1f - p.delay)).coerceIn(0f, 1f)
            if (local <= 0f || local >= 1f) continue
            val x = p.x * size.width + sin(local * 6f + p.spin) * 24f
            val y = -20f + local * p.speed * (size.height + 60f)
            rotate(p.spin + local * 360f, Offset(x, y)) {
                drawRect(p.color, Offset(x - p.size / 2f, y - p.size / 2f), Size(p.size, p.size * 0.6f))
            }
        }
    }
}
