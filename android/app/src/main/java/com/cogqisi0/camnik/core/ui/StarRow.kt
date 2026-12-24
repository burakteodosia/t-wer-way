package com.cogqisi0.camnik.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cogqisi0.camnik.core.theme.CraneAmber
import com.cogqisi0.camnik.core.theme.Graphite600
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StarRow(
    filled: Int,
    modifier: Modifier = Modifier,
    total: Int = 3,
    starSize: Dp = 26.dp,
    gap: Dp = 10.dp
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(gap)
    ) {
        for (index in 0 until total) {
            val active = index < filled
            Canvas(modifier = Modifier.size(starSize)) {
                val path = starPath(size.width / 2f, size.height / 2f, size.minDimension / 2f)
                if (active) {
                    drawPath(path, CraneAmber)
                } else {
                    drawPath(path, Graphite600, style = Stroke(width = 3f))
                }
            }
        }
    }
}

private fun starPath(cx: Float, cy: Float, radius: Float): Path {
    val path = Path()
    val points = 5
    val inner = radius * 0.45f
    for (index in 0 until points * 2) {
        val current = if (index % 2 == 0) radius else inner
        val angle = (PI / points * index - PI / 2).toFloat()
        val point = Offset(cx + current * cos(angle), cy + current * sin(angle))
        if (index == 0) {
            path.moveTo(point.x, point.y)
        } else {
            path.lineTo(point.x, point.y)
        }
    }
    path.close()
    return path
}

@Composable
fun AccentDot(color: Color, modifier: Modifier = Modifier, diameter: Dp = 8.dp) {
    Canvas(modifier = modifier.size(diameter)) {
        drawCircle(color = color, radius = size.minDimension / 2f)
    }
}
