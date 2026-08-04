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
import androidx.compose.ui.graphics.StrokeCap
import kotlinx.coroutines.isActive
import kotlin.math.sqrt
import kotlin.random.Random

data class NetworkParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float
)

@Composable
fun ParticleNetworkAnimation(modifier: Modifier = Modifier) {
    var time by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val startTime = System.nanoTime()
        while (isActive) {
            withFrameNanos { frameTime ->
                time = (frameTime - startTime) / 1_000_000_000f
            }
        }
    }

    val particleCount = 40
    val particles = remember {
        List(particleCount) {
            NetworkParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                vx = (Random.nextFloat() - 0.5f) * 0.005f,
                vy = (Random.nextFloat() - 0.5f) * 0.005f,
                radius = Random.nextFloat() * 3f + 1.5f
            )
        }
    }

    Canvas(modifier = modifier) {
        // Read time to invalidate draw phase
        val dummy = time
        val width = size.width
        val height = size.height

        val maxDistance = (size.minDimension * 0.35f).coerceAtLeast(30f)

        // Update particles
        particles.forEach { p ->
            p.x += p.vx
            p.y += p.vy

            if (p.x < 0f || p.x > 1f) p.vx *= -1
            if (p.y < 0f || p.y > 1f) p.vy *= -1

            p.x = p.x.coerceIn(0f, 1f)
            p.y = p.y.coerceIn(0f, 1f)
        }

        val baseColor = Color(0xFF00F0FF) // Neon Cyan

        // Draw connections
        for (i in 0 until particleCount) {
            val p1 = particles[i]
            val p1X = p1.x * width
            val p1Y = p1.y * height

            for (j in i + 1 until particleCount) {
                val p2 = particles[j]
                val p2X = p2.x * width
                val p2Y = p2.y * height

                val dx = p1X - p2X
                val dy = p1Y - p2Y
                val distance = sqrt(dx * dx + dy * dy)

                if (distance < maxDistance) {
                    val opacity = (1f - (distance / maxDistance)).coerceIn(0f, 1f)
                    drawLine(
                        color = baseColor.copy(alpha = opacity * 0.6f),
                        start = Offset(p1X, p1Y),
                        end = Offset(p2X, p2Y),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Draw particles
        particles.forEach { p ->
            val px = p.x * width
            val py = p.y * height
            drawCircle(
                color = baseColor,
                radius = p.radius,
                center = Offset(px, py)
            )
        }
    }
}
