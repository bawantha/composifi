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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AwesomeCanvasAnimation(modifier: Modifier = Modifier) {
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
        val centerX = width / 2f
        val centerY = height / 2f
        val radius = size.minDimension * 0.4f

        val points = 5
        val colors = listOf(
            Color(0xFFE91E63), // Pink
            Color(0xFF00BCD4), // Cyan
            Color(0xFF8BC34A), // Light Green
            Color(0xFFFFEB3B), // Yellow
            Color(0xFF9C27B0)  // Purple
        )

        for (i in 0 until points) {
            val color = colors[i % colors.size]
            val phaseOffset = i * (PI / 2).toFloat()
            val phaseOffset2 = i * (PI / 3).toFloat()

            path.reset()
            for (j in 0..100) {
                val t = (j.toFloat() / 100) * 2f * PI.toFloat()

                // Cool flower-like pattern (Maurer rose / Lissajous hybrid)
                val r = radius * sin(3f * t + time + phaseOffset2)
                val x = centerX + r * cos(t + time * 0.5f + phaseOffset)
                val y = centerY + r * sin(t + time * 0.7f + phaseOffset)

                if (j == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }

            drawPath(
                path = path,
                color = color,
                style = Stroke(
                    width = 3f + (sin(time * 2f + phaseOffset).toFloat() + 1f) * 1.5f,
                    cap = StrokeCap.Round
                ),
                alpha = 0.9f
            )
        }
    }
}
