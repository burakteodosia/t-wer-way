package com.cogqisi0.camnik.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cogqisi0.camnik.core.theme.CraneAmber
import com.cogqisi0.camnik.core.theme.Graphite700

@Composable
fun InlineNote(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = CraneAmber
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = accent,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .background(Graphite700.copy(alpha = 0.72f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    )
}
