package com.bawantha.composifi

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.random.Random
import kotlinx.coroutines.isActive

data class MeteorParticle(
    var x: Float,
    var y: Float,
    var length: Float,
    var speed: Float,
    var alpha: Float,
    var thickness: Float
)

@Composable
fun MeteorShowerAnimation(
    modifier: Modifier = Modifier,
    particleCount: Int = 20,
    meteorColor: Color = Color(0xFF6BDFE0)
) {
    var time by remember { mutableStateOf(0L) }

    val particles = remember {
        List(particleCount) {
            MeteorParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                length = Random.nextFloat() * 0.2f + 0.1f,
                speed = Random.nextFloat() * 0.01f + 0.005f,
                alpha = Random.nextFloat() * 0.5f + 0.5f,
                thickness = Random.nextFloat() * 3f + 1f
            )
        }
    }

    LaunchedEffect(Unit) {
        val startTime = System.nanoTime()
        while (isActive) {
            withFrameNanos { frameTime ->
                time = frameTime - startTime
            }
        }
    }

    Canvas(modifier = modifier) {
        // Read time to invalidate
        val currentTime = time

        val width = size.width
        val height = size.height

        particles.forEach { particle ->
            // Update particle
            particle.x -= particle.speed
            particle.y += particle.speed

            if (particle.x < -0.2f || particle.y > 1.2f) {
                particle.x = Random.nextFloat() * 1.2f + 0.2f
                particle.y = -0.2f
                particle.length = Random.nextFloat() * 0.2f + 0.1f
                particle.speed = Random.nextFloat() * 0.01f + 0.005f
            }

            val startX = particle.x * width
            val startY = particle.y * height

            val endX = startX + (particle.length * width)
            val endY = startY - (particle.length * height)

            drawLine(
                color = meteorColor.copy(alpha = particle.alpha),
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = particle.thickness,
                cap = StrokeCap.Round
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MeteorShowerAnimationPreview() {
    Box(
        modifier = Modifier
            .size(300.dp)
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        MeteorShowerAnimation(
            modifier = Modifier.fillMaxSize(),
            meteorColor = Color(0xFFCB2790)
        )
    }
}