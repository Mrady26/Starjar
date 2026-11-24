package com.example.starjar.ui

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.util.lerp
import kotlin.math.cos
import kotlin.math.sin

private const val MAX_VISIBLE_STARS = 25

/**
 * The star jar. When [stars] goes up, one new star drops in with a chime.
 * [initialPrevious] is the count the child saw last time, so a star the parent
 * gave while the child was away still drops in when they come back.
 */
@Composable
fun StarJar(
    stars: Int,
    initialPrevious: Int,
    onSeen: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val drop = remember { Animatable(1f) }
    var previous by remember { mutableIntStateOf(initialPrevious) }

    LaunchedEffect(stars) {
        if (stars > previous) {
            playChime()
            drop.snapTo(0f)
            drop.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
        }
        previous = stars
        onSeen(stars)
    }

    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxHeight().aspectRatio(0.86f)) {
            val w = size.width
            val h = size.height
            val bodyL = w * 0.12f
            val bodyR = w * 0.88f
            val bodyT = h * 0.2f
            val bodyB = h * 0.96f
            val bodyW = bodyR - bodyL
            val corner = CornerRadius(w * 0.14f)

            drawOval(Color(0x22000000), Offset(bodyL, bodyB - h * 0.02f), Size(bodyW, h * 0.05f))
            drawRoundRect(Color(0xBFCDEBF7), Offset(bodyL, bodyT), Size(bodyW, bodyB - bodyT), corner)

            val r = bodyW / 11f
            val gap = bodyW / 5.2f
            fun starCenter(i: Int): Offset {
                val col = i % 5
                val row = i / 5
                return Offset(bodyL + gap * (col + 0.6f), bodyB - gap * (row + 0.7f))
            }

            val total = stars.coerceAtMost(MAX_VISIBLE_STARS)
            val falling = drop.value < 1f && total > 0
            val resting = if (falling) total - 1 else total
            for (i in 0 until resting) {
                val c = starCenter(i)
                drawStar(c.x, c.y, r)
            }
            if (falling) {
                val target = starCenter(total - 1)
                drawStar(target.x, lerp(h * 0.02f, target.y, drop.value), r * 1.15f)
            }

            drawRoundRect(
                Color(0xFF78B7D0), Offset(bodyL, bodyT), Size(bodyW, bodyB - bodyT), corner,
                style = Stroke(width = w * 0.016f)
            )
            drawRoundRect(Color(0xFFB8803F), Offset(w * 0.25f, h * 0.04f), Size(w * 0.5f, h * 0.14f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFFD29A57), Offset(w * 0.25f, h * 0.04f), Size(w * 0.5f, h * 0.04f), CornerRadius(w * 0.02f))
        }
    }
}

private fun DrawScope.drawStar(cx: Float, cy: Float, r: Float) {
    val path = starPath(cx, cy, r)
    drawPath(path, Palette.Gold)
    drawPath(path, Palette.GoldDeep, style = Stroke(width = r * 0.12f, join = StrokeJoin.Round))
}

internal fun starPath(cx: Float, cy: Float, r: Float): Path {
    val path = Path()
    val inner = r * 0.45f
    for (i in 0 until 10) {
        val angle = Math.toRadians((-90 + i * 36).toDouble())
        val radius = if (i % 2 == 0) r else inner
        val x = cx + (radius * cos(angle)).toFloat()
        val y = cy + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

internal fun playChime() {
    try {
        val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
        tone.startTone(ToneGenerator.TONE_PROP_ACK, 250)
        Handler(Looper.getMainLooper()).postDelayed({ tone.release() }, 500)
    } catch (e: Exception) {
        // No sound is fine.
    }
}
