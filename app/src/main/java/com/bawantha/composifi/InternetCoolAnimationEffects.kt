package com.bawantha.composifi

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import kotlinx.coroutines.isActive
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun InternetCoolAnimationEffects(modifier: Modifier = Modifier) {
    var time by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val startTime = System.nanoTime()
        while (isActive) {
            withFrameNanos { frameTime ->
                time = (frameTime - startTime) / 1_000_000_000f
            }
        }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val center = Offset(width / 2f, height / 2f)
        val radius = size.minDimension * 0.35f

        val numLines = 40
        for (i in 0 until numLines) {
            val angle = i * (Math.PI * 2 / numLines).toFloat() + time * 0.5f
            val x1 = center.x + radius * cos(angle) * (1 + 0.5f * sin(time * 2f + angle))
            val y1 = center.y + radius * sin(angle) * (1 + 0.5f * cos(time * 2f + angle))

            val angle2 = angle + Math.PI.toFloat()
            val x2 = center.x + radius * cos(angle2) * (1 + 0.5f * sin(time * 2f + angle2))
            val y2 = center.y + radius * sin(angle2) * (1 + 0.5f * cos(time * 2f + angle2))

            val hue = (i * (360f / numLines) + time * 50f) % 360f
            val color = Color.hsv(hue, 0.8f, 1f)

            drawLine(
                color = color,
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
    }
}
