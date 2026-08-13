package com.bawantha.composifi

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HexagonGridAnimation(modifier: Modifier = Modifier) {
    var time by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        val startTime = System.nanoTime()
        while (isActive) {
            withInfiniteAnimationFrameNanos { frameTime ->
                time = (frameTime - startTime) / 1_000_000_000f
            }
        }
    }

    val hexagonPath = remember { Path() }

    Canvas(modifier = modifier) {
        val radius = size.minDimension / 8f
        val hexWidth = radius * kotlin.math.sqrt(3f)
        val hexHeight = radius * 2f

        val cols = (size.width / hexWidth).toInt() + 2
        val rows = (size.height / (hexHeight * 0.75f)).toInt() + 2

        for (row in -1..rows) {
            for (col in -1..cols) {
                val xOffset = col * hexWidth + if (row % 2 == 1) hexWidth / 2f else 0f
                val yOffset = row * hexHeight * 0.75f

                val centerX = xOffset
                val centerY = yOffset

                val dx = centerX - size.width / 2f
                val dy = centerY - size.height / 2f
                val distance = kotlin.math.sqrt(dx * dx + dy * dy)

                val phase = distance / 100f - time * 2f
                val scale = (sin(phase) + 1f) / 2f * 0.8f + 0.2f
                val hue = (time * 50f + distance) % 360f

                translate(left = centerX, top = centerY) {
                    hexagonPath.reset()
                    for (i in 0 until 6) {
                        val angle = (PI / 3 * i).toFloat()
                        val px = cos(angle) * radius * scale
                        val py = sin(angle) * radius * scale
                        if (i == 0) {
                            hexagonPath.moveTo(px, py)
                        } else {
                            hexagonPath.lineTo(px, py)
                        }
                    }
                    hexagonPath.close()

                    drawPath(
                        path = hexagonPath,
                        color = Color.hsv(hue, 0.8f, 1f),
                        style = Stroke(width = 3f)
                    )
                }
            }
        }
    }
}
