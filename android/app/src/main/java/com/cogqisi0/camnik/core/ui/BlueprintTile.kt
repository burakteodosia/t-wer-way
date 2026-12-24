package com.cogqisi0.camnik.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cogqisi0.camnik.core.theme.CraneAmber
import com.cogqisi0.camnik.core.theme.Graphite900
import com.cogqisi0.camnik.core.theme.TextPrimary
import com.cogqisi0.camnik.core.theme.TextSecondary
import com.cogqisi0.camnik.core.theme.TextTertiary
import com.cogqisi0.camnik.core.theme.Violet300
import com.cogqisi0.camnik.core.theme.Violet600

@Composable
fun BlueprintTile(
    blueprintId: Int,
    name: String,
    passive: String,
    costText: String,
    owned: Boolean,
    equipped: Boolean,
    affordable: Boolean,
    stateText: String,
    ribbonText: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when {
        equipped -> Violet600
        owned -> Violet300
        affordable -> CraneAmber
        else -> null
    }
    GlassPanel(
        modifier = modifier
            .height(142.dp)
            .clickable(onClick = onTap)
            .semantics {
                contentDescription = name
                stateDescription = stateText
            },
        radius = 18.dp,
        accent = accent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SectionSprite(
                blueprintId = blueprintId,
                description = null,
                modifier = Modifier
                    .size(50.dp)
                    .alpha(if (owned) 1f else 0.18f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                color = if (owned) TextPrimary else TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (owned) passive else costText,
                style = MaterialTheme.typography.labelSmall,
                color = if (owned) TextSecondary else TextTertiary,
                textAlign = TextAlign.Center
            )
            val chip = equipped || (!owned && affordable)
            if (chip) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .background(if (equipped) Violet600 else CraneAmber, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = ribbonText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Graphite900
                    )
                }
            }
        }
    }
}
