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
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun EnergySphereAnimation(modifier: Modifier = Modifier) {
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
        val radius = size.minDimension * 0.4f
        val center = Offset(width / 2f, height / 2f)

        val numRings = 10
        val pointsPerRing = 40

        for (i in 0 until numRings) {
            val ringOffset = i * (PI.toFloat() / numRings)
            val ringRadius = radius * (0.5f + 0.5f * sin(time * 2f + ringOffset))

            for (j in 0 until pointsPerRing) {
                val angle = j * (2f * PI.toFloat() / pointsPerRing)
                val x = center.x + ringRadius * cos(angle + time)
                val y = center.y + ringRadius * sin(angle + time) * cos(ringOffset + time * 0.5f)

                val alphaValue = (0.5f + 0.5f * sin(time * 3f + i)).coerceIn(0f, 1f)
                val pointRadius = (2f + 2f * sin(time * 4f + j)).coerceAtLeast(0f)

                drawCircle(
                    color = Color.Cyan.copy(alpha = alphaValue),
                    radius = pointRadius,
                    center = Offset(x, y)
                )
            }

            drawCircle(
                color = Color.Magenta.copy(alpha = 0.3f),
                radius = ringRadius,
                center = center,
                style = Stroke(width = 1f)
            )
        }
    }
}
