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
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SupernovaAnimation(modifier: Modifier = Modifier) {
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
        val maxRadius = size.minDimension / 2f

        // Draw expanding rings
        for (i in 0 until 5) {
            val ringTime = (time + i * 0.5f) % 2.5f
            val radius = maxRadius * (ringTime / 2.5f)
            val alpha = 1f - (ringTime / 2.5f)

            drawCircle(
                color = Color(0xFF00F0FF).copy(alpha = alpha.coerceIn(0f, 1f)),
                radius = radius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 4f)
            )
        }

        // Draw inner core
        val coreScale = 0.8f + 0.2f * sin(time * 5f)
        drawCircle(
            color = Color(0xFFFF007F),
            radius = maxRadius * 0.2f * coreScale,
            center = Offset(centerX, centerY)
        )
    }
}
