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
fun TorusKnotAnimation(modifier: Modifier = Modifier) {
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
        val R = size.minDimension * 0.25f // Major radius
        val r = size.minDimension * 0.15f // Minor radius

        val points = 200
        val p = 3f
        val q = 2f

        path.reset()
        for (i in 0..points) {
            val t = (i.toFloat() / points) * 2f * PI.toFloat() * p

            // Torus knot equations with time-based rotation
            val currentT = t + time

            // X and Y projection of Torus Knot
            val x = (R + r * cos(q * currentT / p)) * cos(currentT)
            val y = (R + r * cos(q * currentT / p)) * sin(currentT)
            val z = r * sin(q * currentT / p)

            // Simple 3D projection to 2D
            val scale = 200f / (200f + z)
            val projectedX = centerX + x * scale
            val projectedY = centerY + y * scale

            if (i == 0) {
                path.moveTo(projectedX.toFloat(), projectedY.toFloat())
            } else {
                path.lineTo(projectedX.toFloat(), projectedY.toFloat())
            }
        }

        drawPath(
            path = path,
            color = Color(0xFF00FFCC), // Cool Cyan
            style = Stroke(width = 4f, cap = StrokeCap.Round),
            alpha = 0.9f
        )
    }
}
