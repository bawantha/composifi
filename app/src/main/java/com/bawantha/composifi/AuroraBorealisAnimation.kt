package com.bawantha.composifi

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import kotlinx.coroutines.isActive
import kotlin.math.sin

@Composable
fun AuroraBorealisAnimation(modifier: Modifier = Modifier) {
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

        val colors = listOf(
            Color(0xFF00FF9D).copy(alpha = 0.6f),
            Color(0xFF00B8FF).copy(alpha = 0.6f),
            Color(0xFF8A2BE2).copy(alpha = 0.6f)
        )

        for (i in 0 until 3) {
            path.reset()
            path.moveTo(0f, height)

            val waveHeight = height * 0.4f
            val frequency = 3f / width
            val phase = time * (1f + i * 0.5f)

            for (x in 0..width.toInt() step 10) {
                val y = height / 2f +
                        sin(x * frequency + phase) * waveHeight * sin(time * 0.5f + i) +
                        sin(x * frequency * 0.5f - phase) * waveHeight * 0.5f

                path.lineTo(x.toFloat(), y)
            }

            path.lineTo(width, height)
            path.close()

            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors[i],
                        Color.Transparent
                    ),
                    startY = height * 0.2f,
                    endY = height
                ),
                style = Fill
            )
        }
    }
}
