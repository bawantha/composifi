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

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerX = width / 2f
        val centerY = height / 2f
        val scale = size.minDimension * 0.4f

        val pointsCount = 100
        val trailCount = 30

        // Draw the background infinity track
        for (i in 0 until pointsCount) {
            val t = (i.toFloat() / pointsCount) * 2 * PI
            val x = centerX + scale * sin(t) / (1 + cos(t) * cos(t))
            val y = centerY + scale * sin(t) * cos(t) / (1 + cos(t) * cos(t))

            drawCircle(
                color = Color.DarkGray.copy(alpha = 0.3f),
                radius = 2f,
                center = Offset(x.toFloat(), y.toFloat())
            )
        }

        // Draw glowing moving particles (Cyan)
        for (i in 0 until trailCount) {
            val offsetTime = time * 1.5f - i * 0.03f
            val t = (offsetTime % (2 * PI))
            val x = centerX + scale * sin(t) / (1 + cos(t) * cos(t))
            val y = centerY + scale * sin(t) * cos(t) / (1 + cos(t) * cos(t))

            val alpha = 1f - (i.toFloat() / trailCount)
            val radius = 6f - (i.toFloat() / trailCount) * 4f

            drawCircle(
                color = Color(0xFF00E5FF).copy(alpha = alpha),
                radius = radius.toFloat(),
                center = Offset(x.toFloat(), y.toFloat())
            )
        }

        // Second trail (Pink, offset by PI)
        for (i in 0 until trailCount) {
            val offsetTime = time * 1.5f - i * 0.03f + PI.toFloat()
            val t = (offsetTime % (2 * PI))
            val x = centerX + scale * sin(t) / (1 + cos(t) * cos(t))
            val y = centerY + scale * sin(t) * cos(t) / (1 + cos(t) * cos(t))

            val alpha = 1f - (i.toFloat() / trailCount)
            val radius = 6f - (i.toFloat() / trailCount) * 4f

            drawCircle(
                color = Color(0xFFFF007F).copy(alpha = alpha),
                radius = radius.toFloat(),
                center = Offset(x.toFloat(), y.toFloat())
            )
        }
    }
}
