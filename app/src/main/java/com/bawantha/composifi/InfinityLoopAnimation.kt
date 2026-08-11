package com.bawantha.composifi

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.isActive

@Composable
fun InfinityLoopAnimation(modifier: Modifier = Modifier) {
    var time by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (isActive) {
            withFrameNanos { frameTimeNanos ->
                time = (frameTimeNanos / 1000000000f) % (2f * Math.PI.toFloat())
            }
        }
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val center = Offset(width / 2, height / 2)
        val a = size.minDimension / 2.5f

        // Draw the infinity path
        for (i in 0 until 100) {
            val t = time + (i * 2 * Math.PI / 100).toFloat()
            // Lemniscate of Bernoulli
            val denominator = 1 + sin(t) * sin(t)
            val x = (a * cos(t) / denominator)
            val y = (a * sin(t) * cos(t) / denominator)

            val alpha = (100f - i) / 100f

            val hue = ((time * 180f / Math.PI.toFloat()) + i * 3.6f) % 360f
            val color = Color.hsv(hue = hue, saturation = 1f, value = 1f).copy(alpha = alpha)

            val radius = 2f + (100f - i) / 20f

            drawCircle(
                color = color,
                radius = radius,
                center = Offset(center.x + x, center.y + y)
            )
        }
    }
}

@Preview
@Composable
fun InfinityLoopAnimationPreview() {
    InfinityLoopAnimation(modifier = Modifier.size(100.dp))
}
