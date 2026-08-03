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
        val radius = size.minDimension * 0.15f

        val points = 200
        val p = 3f
        val q = 4f

        path.reset()

        for (i in 0..points) {
            val t = (i.toFloat() / points) * 2f * PI.toFloat() * p + time * 0.5f

            // Torus knot equations
            val r = cos(q * (t / p)) + 2f
            val x = r * cos(t)
            val y = r * sin(t)
            val z = sin(q * (t / p))

            // Add some 3D rotation around Y and X axis based on time
            val rotY_x = x * cos(time * 0.5f) - z * sin(time * 0.5f)
            val rotY_z = x * sin(time * 0.5f) + z * cos(time * 0.5f)

            val rotX_y = y * cos(time * 0.3f) - rotY_z * sin(time * 0.3f)
            val rotX_z = y * sin(time * 0.3f) + rotY_z * cos(time * 0.3f)

            // Projection
            val scale = 2f / (4f - rotX_z)
            val screenX = centerX + rotY_x * radius * scale * 2f
            val screenY = centerY + rotX_y * radius * scale * 2f

            if (i == 0) {
                path.moveTo(screenX.toFloat(), screenY.toFloat())
            } else {
                path.lineTo(screenX.toFloat(), screenY.toFloat())
            }
        }

        // Draw the path with a glowing color
        val hue = (time * 50f) % 360f
        val color = Color.hsv(hue, 0.8f, 1f)

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 5f, cap = StrokeCap.Round),
            alpha = 0.9f
        )
    }
}
