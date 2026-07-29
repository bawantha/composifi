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
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.isActive

@Composable
fun InfinityTunnelAnimation(modifier: Modifier = Modifier) {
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
        val numSquares = 20
        val maxRadius = size.minDimension / 2f

        for (i in 0 until numSquares) {
            val progress = (i.toFloat() / numSquares + time * 0.5f) % 1f
            val scale = progress * progress // ease in to simulate perspective
            val size = maxRadius * 2f * scale

            // Fade out as it comes closer to viewer
            val alpha = if (progress > 0.8f) {
                1f - (progress - 0.8f) / 0.2f
            } else if (progress < 0.1f) {
                progress / 0.1f
            } else {
                1f
            }

            val hue = (time * 100f + i * 18f) % 360f
            val color = Color.hsv(hue, 0.8f, 1f)

            rotate(degrees = time * 20f + i * 5f, pivot = center) {
                drawRect(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(center.x - size / 2f, center.y - size / 2f),
                    size = androidx.compose.ui.geometry.Size(size, size),
                    style = Stroke(width = 4f)
                )
            }
        }
    }
}
