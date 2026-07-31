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
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun InternetCoolAnimationEffect(modifier: Modifier = Modifier) {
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
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = size.minDimension / 4f

        for (i in 0 until 6) {
            val angle = time * 2f + (i * Math.PI / 3).toFloat()
            val xOffset = cos(angle) * baseRadius
            val yOffset = sin(angle) * baseRadius

            drawCircle(
                color = Color.Cyan.copy(alpha = 0.5f),
                radius = baseRadius * (0.5f + 0.5f * sin(time * 3f + i)),
                center = center + Offset(xOffset, yOffset),
                style = Stroke(width = 4f)
            )
            drawCircle(
                color = Color.Magenta.copy(alpha = 0.5f),
                radius = baseRadius * (0.5f + 0.5f * cos(time * 3f + i)),
                center = center - Offset(xOffset, yOffset),
                style = Stroke(width = 4f)
            )
        }
    }
}
