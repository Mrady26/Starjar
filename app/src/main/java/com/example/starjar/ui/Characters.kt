package com.example.starjar.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp

val CharacterKeys = listOf("bear", "rabbit", "cat")

/** Draws a friendly animal face centred at [c] with face radius [r] (ears reach up to 2r above c). */
fun DrawScope.drawCharacter(key: String, c: Offset, r: Float) {
    val fur = when (key) {
        "rabbit" -> Color(0xFFF5F0FA)
        "cat" -> Color(0xFFFFB066)
        else -> Color(0xFFB8803F)
    }
    val inner = when (key) {
        "rabbit" -> Color(0xFFFFB6C9)
        "cat" -> Color(0xFFFFE0B8)
        else -> Color(0xFFE6C28F)
    }
    when (key) {
        "rabbit" -> {
            drawOval(fur, Offset(c.x - r * 0.8f, c.y - r * 2.0f), Size(r * 0.65f, r * 1.6f))
            drawOval(fur, Offset(c.x + r * 0.15f, c.y - r * 2.0f), Size(r * 0.65f, r * 1.6f))
            drawOval(inner, Offset(c.x - r * 0.62f, c.y - r * 1.8f), Size(r * 0.3f, r * 1.2f))
            drawOval(inner, Offset(c.x + r * 0.32f, c.y - r * 1.8f), Size(r * 0.3f, r * 1.2f))
        }
        "cat" -> {
            val left = Path().apply {
                moveTo(c.x - r * 0.95f, c.y - r * 0.1f)
                lineTo(c.x - r * 0.8f, c.y - r * 1.35f)
                lineTo(c.x - r * 0.15f, c.y - r * 0.8f)
                close()
            }
            val right = Path().apply {
                moveTo(c.x + r * 0.95f, c.y - r * 0.1f)
                lineTo(c.x + r * 0.8f, c.y - r * 1.35f)
                lineTo(c.x + r * 0.15f, c.y - r * 0.8f)
                close()
            }
            drawPath(left, fur)
            drawPath(right, fur)
        }
        else -> {
            drawCircle(fur, r * 0.38f, Offset(c.x - r * 0.75f, c.y - r * 0.8f))
            drawCircle(fur, r * 0.38f, Offset(c.x + r * 0.75f, c.y - r * 0.8f))
            drawCircle(inner, r * 0.2f, Offset(c.x - r * 0.75f, c.y - r * 0.8f))
            drawCircle(inner, r * 0.2f, Offset(c.x + r * 0.75f, c.y - r * 0.8f))
        }
    }
    drawCircle(fur, r, c)
    drawOval(inner, Offset(c.x - r * 0.45f, c.y + r * 0.05f), Size(r * 0.9f, r * 0.6f))
    drawCircle(Palette.Ink, r * 0.1f, Offset(c.x - r * 0.35f, c.y - r * 0.15f))
    drawCircle(Palette.Ink, r * 0.1f, Offset(c.x + r * 0.35f, c.y - r * 0.15f))
    drawCircle(Palette.Ink, r * 0.12f, Offset(c.x, c.y + r * 0.2f))
}

@Composable
fun CharacterFace(key: String, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        drawCharacter(key, Offset(this.size.width / 2f, this.size.height * 0.68f), this.size.width * 0.3f)
    }
}
