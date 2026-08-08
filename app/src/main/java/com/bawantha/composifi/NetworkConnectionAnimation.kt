package com.bawantha.composifi

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.isActive
import kotlin.math.sqrt
import kotlin.random.Random

data class NetworkParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float
)

@Composable
fun NetworkConnectionAnimation(modifier: Modifier = Modifier) {
    var time by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val startTime = System.nanoTime()
        while (isActive) {
            withFrameNanos { frameTime ->
                time = (frameTime - startTime) / 1_000_000_000f
            }
        }
    }

    val particleCount = 30
    val particles = remember {
        List(particleCount) {
            NetworkParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                vx = (Random.nextFloat() - 0.5f) * 0.05f,
                vy = (Random.nextFloat() - 0.5f) * 0.05f
            )
        }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Read time to ensure recomposition
        val currentTime = time

        val maxDistance = (width.coerceAtMost(height)) * 0.3f

        // Update positions (in normalized space 0..1)
        particles.forEach { p ->
            p.x += p.vx
            p.y += p.vy

            // Bounce off edges
            if (p.x < 0f || p.x > 1f) p.vx *= -1
            if (p.y < 0f || p.y > 1f) p.vy *= -1

            p.x = p.x.coerceIn(0f, 1f)
            p.y = p.y.coerceIn(0f, 1f)
        }

        // Draw connections
        for (i in particles.indices) {
            for (j in i + 1 until particles.size) {
                val p1 = particles[i]
                val p2 = particles[j]

                val x1 = p1.x * width
                val y1 = p1.y * height
                val x2 = p2.x * width
                val y2 = p2.y * height

                val dx = x1 - x2
                val dy = y1 - y2
                val distance = sqrt(dx * dx + dy * dy)

                if (distance < maxDistance) {
                    val opacity = 1f - (distance / maxDistance)
                    drawLine(
                        color = Color(0xFF00F0FF).copy(alpha = opacity),
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 2f
                    )
                }
            }
        }

        // Draw particles
        particles.forEach { p ->
            drawCircle(
                color = Color(0xFF00F0FF),
                radius = 4f,
                center = Offset(p.x * width, p.y * height)
            )
        }
    }
}
