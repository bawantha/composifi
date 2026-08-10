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

data class FlyingHexagonParticle(
    val zOffset: Float,
    val angle: Float,
    val distance: Float,
    val color: Color
)

class HexagonDrawItem(
    var particle: FlyingHexagonParticle? = null,
    var currentZ: Float = 0f
)

@Composable
fun FlyingHexagonsAnimation(modifier: Modifier = Modifier) {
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
    val particles = remember {
        val colors = listOf(
            Color(0xFFE91E63), // Pink
            Color(0xFF2196F3), // Blue
            Color(0xFF4CAF50), // Green
            Color(0xFFFFC107)  // Yellow
        )
        List(30) { i ->
            FlyingHexagonParticle(
                zOffset = (i.toFloat() / 30f) * 10f, // Initial Z
                angle = (i.toFloat() / 30f) * 2f * PI.toFloat(),
                distance = 0.3f + (i % 3) * 0.2f, // Distance from center
                color = colors[i % colors.size]
            )
        }
    }

    // Pre-allocate the list for drawing to avoid memory churn
    val drawItems = remember {
        MutableList(30) { HexagonDrawItem() }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerX = width / 2f
        val centerY = height / 2f
        val maxRadius = size.minDimension / 2f

        // Update pre-allocated list
        for (i in particles.indices) {
            val particle = particles[i]
            val z = (particle.zOffset - time * 2f) % 10f
            val actualZ = if (z < 0) z + 10f else z

            drawItems[i].particle = particle
            drawItems[i].currentZ = actualZ
        }

        // Sort by depth
        drawItems.sortWith { a, b -> b.currentZ.compareTo(a.currentZ) }

        for (i in drawItems.indices) {
            val item = drawItems[i]
            val particle = item.particle ?: continue
            val z = item.currentZ

            // The closer (smaller z), the larger it appears and further from center
            val scale = 1f / (z + 0.1f)

            // Orbiting effect over time
            val currentAngle = particle.angle + time * 0.5f

            val x = centerX + cos(currentAngle) * particle.distance * maxRadius * scale * 2f
            val y = centerY + sin(currentAngle) * particle.distance * maxRadius * scale * 2f

            val hexRadius = maxRadius * 0.3f * scale

            // Skip if completely out of bounds
            if (x < -hexRadius || x > width + hexRadius || y < -hexRadius || y > height + hexRadius) {
                continue
            }

            path.reset()
            for (j in 0..6) {
                val angle = j * (PI / 3).toFloat()
                val px = x + cos(angle) * hexRadius
                val py = y + sin(angle) * hexRadius

                if (j == 0) {
                    path.moveTo(px, py)
                } else {
                    path.lineTo(px, py)
                }
            }

            // Alpha fades out as it gets closer to avoid sudden disappearances, and fades in at far end
            val alpha = when {
                z < 1f -> z // Fades out near camera
                z > 8f -> (10f - z) / 2f // Fades in at far distance
                else -> 1f
            }.coerceIn(0f, 1f)

            drawPath(
                path = path,
                color = particle.color,
                style = Stroke(
                    width = (2f * scale).coerceAtMost(20f),
                    cap = StrokeCap.Round
                ),
                alpha = alpha
            )
        }
    }
}
