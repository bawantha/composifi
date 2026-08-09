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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StringArtAnimation(modifier: Modifier = Modifier) {
    var time by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val startTime = System.nanoTime()
        while (isActive) {
            withFrameNanos { frameTime ->
                time = (frameTime - startTime) / 1_000_000_000f
            }
        }
    }

    val path = remember { Path() }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val radius = size.minDimension * 0.45f
        val center = Offset(width / 2f, height / 2f)

        val points = 150
        val multiplier = (time * 0.2f) % points

        path.reset()

        for (i in 0 until points) {
            val angle1 = (i.toFloat() / points) * 2f * PI.toFloat() - PI.toFloat() / 2f
            val x1 = center.x + radius * cos(angle1)
            val y1 = center.y + radius * sin(angle1)

            val nextPoint = (i * multiplier) % points
            val angle2 = (nextPoint / points) * 2f * PI.toFloat() - PI.toFloat() / 2f
            val x2 = center.x + radius * cos(angle2)
            val y2 = center.y + radius * sin(angle2)

            path.moveTo(x1, y1)
            path.lineTo(x2, y2)
        }

        val hue = (time * 50f) % 360f
        val color = Color.hsv(hue, 0.8f, 1f)

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2f),
            alpha = 0.5f
        )
    }
}
