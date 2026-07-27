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
import androidx.compose.ui.graphics.drawscope.Fill
import kotlinx.coroutines.isActive
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PendulumWaveAnimation(modifier: Modifier = Modifier) {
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
        val numPendulums = 15
        val dotRadius = height / (numPendulums * 2f) * 0.8f

        for (i in 0 until numPendulums) {
            val freq = 0.5f + i * 0.05f
            val phase = time * freq * 2f * Math.PI.toFloat()
            val x = width / 2f + (width / 2f - dotRadius) * sin(phase).toFloat()
            val y = dotRadius + i * (height - 2 * dotRadius) / (numPendulums - 1).toFloat()

            val hue = (i * 360f / numPendulums + time * 50f) % 360f
            val color = Color.hsv(hue = hue, saturation = 0.8f, value = 1f)

            drawCircle(
                color = color,
                radius = dotRadius,
                center = Offset(x, y),
                style = Fill
            )
        }
    }
}
