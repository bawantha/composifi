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
fun InfinityLoopAnimation(modifier: Modifier = Modifier) {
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
        // Use relative sizing
        val a = size.minDimension * 0.4f

        val points = 100
        path.reset()

        for (i in 0..points) {
            val t = (i.toFloat() / points) * 2f * PI.toFloat()
            // Lemniscate of Bernoulli
            val denominator = 1 + sin(t) * sin(t)
            val x = centerX + (a * cos(t)) / denominator
            val y = centerY + (a * sin(t) * cos(t)) / denominator

            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        // Draw the background path
        drawPath(
            path = path,
            color = Color.Gray.copy(alpha = 0.3f),
            style = Stroke(width = 8f, cap = StrokeCap.Round)
        )

        // Draw the moving dot
        // time * speed
        val currentT = (time * 2f) % (2f * PI.toFloat())
        val currentDenominator = 1 + sin(currentT) * sin(currentT)
        val currentX = centerX + (a * cos(currentT)) / currentDenominator
        val currentY = centerY + (a * sin(currentT) * cos(currentT)) / currentDenominator

        drawCircle(
            color = Color(0xFF00F0FF), // Neon Cyan
            radius = 16f,
            center = Offset(currentX, currentY)
        )
    }
}
