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

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerX = width / 2f
        val centerY = height / 2f
        val scale = size.minDimension * 0.15f

        val points = 300
        val p = 2 // Number of wraps around the torus axis
        val q = 3 // Number of wraps around the torus tube

        data class Point3D(val x: Float, val y: Float, val z: Float, val t: Float)

        val projectedPoints = mutableListOf<Point3D>()

        for (i in 0 until points) {
            val t = i.toFloat() / points * 2f * PI.toFloat()
            val r = cos(q * t) + 2f

            val x = r * cos(p * t)
            val y = r * sin(p * t)
            val z = -sin(q * t)

            // Rotation based on time
            val rotX = x * cos(time) - z * sin(time)
            val rotZ = x * sin(time) + z * cos(time)

            val rotY = y * cos(time * 0.5f) - rotZ * sin(time * 0.5f)
            val finalZ = y * sin(time * 0.5f) + rotZ * cos(time * 0.5f)

            projectedPoints.add(Point3D(rotX.toFloat(), rotY.toFloat(), finalZ.toFloat(), t))
        }

        // Depth sorting
        projectedPoints.sortBy { it.z }

        projectedPoints.forEach { point ->
            val screenX = centerX + point.x * scale
            val screenY = centerY + point.y * scale

            // Hue based on parameter 't' and time
            val hue = ((point.t / (2 * PI) * 360f + time * 50f) % 360f).toFloat()
            val color = Color.hsv(hue, 0.8f, 1f)

            // Size based on depth
            val radius = (point.z + 2f) * scale * 0.15f

            drawCircle(
                color = color,
                radius = radius,
                center = Offset(screenX, screenY),
                alpha = 0.8f
            )
        }
    }
}
