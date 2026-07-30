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
import kotlinx.coroutines.isActive
import kotlin.math.PI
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
        val minFreq = 1.0f
        val maxFreq = 2.0f

        val spacing = width / numPendulums

        for (i in 0 until numPendulums) {
            val progress = i.toFloat() / (numPendulums - 1)
            val freq = minFreq + (maxFreq - minFreq) * progress
            val hue = progress * 360f
            val color = Color.hsv(hue, 1f, 1f)

            val x = spacing * i + spacing / 2
            val maxAmplitude = height * 0.4f

            val yOffset = maxAmplitude * sin(2 * PI.toFloat() * freq * time)
            val y = height / 2 + yOffset

            drawCircle(
                color = color,
                radius = spacing * 0.4f,
                center = Offset(x, y)
            )
        }
    }
}
