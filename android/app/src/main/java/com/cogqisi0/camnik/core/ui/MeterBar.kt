package com.cogqisi0.camnik.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.cogqisi0.camnik.core.theme.Graphite600
import com.cogqisi0.camnik.core.theme.TextTertiary
import kotlin.math.abs

@Composable
fun MeterBar(
    label: String,
    fraction: Float,
    accent: Color,
    stateText: String,
    modifier: Modifier = Modifier,
    centreZero: Boolean = false
) {
    Column(modifier = modifier.semantics { stateDescription = stateText }) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextTertiary
        )
        Spacer(modifier = Modifier.height(5.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(color = Graphite600, cornerRadius = radius)
            if (centreZero) {
                val centre = size.width / 2f
                val clamped = fraction.coerceIn(-1f, 1f)
                val span = abs(clamped) * (size.width / 2f)
                val left = if (clamped >= 0f) centre else centre - span
                if (span > 1f) {
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(left, 0f),
                        size = Size(span, size.height),
                        cornerRadius = radius
                    )
                }
                drawRect(
                    color = TextTertiary,
                    topLeft = Offset(centre - 1f, 0f),
                    size = Size(2f, size.height)
                )
            } else {
                val span = fraction.coerceIn(0f, 1f) * size.width
                if (span > 1f) {
                    drawRoundRect(
                        color = accent,
                        size = Size(span, size.height),
                        cornerRadius = radius
                    )
                }
            }
        }
    }
}
