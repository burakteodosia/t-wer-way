package com.cogqisi0.camnik.presentation.missions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cogqisi0.camnik.R
import com.cogqisi0.camnik.core.di.AppViewModelFactory
import com.cogqisi0.camnik.core.theme.CraneAmber
import com.cogqisi0.camnik.core.theme.Graphite900
import com.cogqisi0.camnik.core.theme.MenuHaze
import com.cogqisi0.camnik.core.theme.TextPrimary
import com.cogqisi0.camnik.core.theme.TextSecondary
import com.cogqisi0.camnik.core.theme.TextTertiary
import com.cogqisi0.camnik.core.theme.Violet300
import com.cogqisi0.camnik.core.theme.Violet600
import com.cogqisi0.camnik.core.ui.AppTopBar
import com.cogqisi0.camnik.core.ui.GlassPanel
import com.cogqisi0.camnik.core.ui.InlineNote
import com.cogqisi0.camnik.core.ui.MeterBar
import com.cogqisi0.camnik.core.ui.ScreenBackdrop
import com.cogqisi0.camnik.core.ui.SecondaryButton
import com.cogqisi0.camnik.core.ui.missionTitleRes

@Composable
fun MissionsPanel(onMenu: () -> Unit) {
    val missionsViewModel: MissionsViewModel = viewModel(factory = AppViewModelFactory)
    val state by missionsViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        missionsViewModel.refresh()
    }

    MissionsContent(
        state = state,
        onClaim = { id -> missionsViewModel.onClaim(id) },
        onMenu = onMenu
    )
}

@Composable
private fun MissionsContent(
    state: MissionsUiState,
    onClaim: (Int) -> Unit,
    onMenu: () -> Unit
) {
    ScreenBackdrop(
        imageAlpha = 0.45f,
        gradient = listOf(
            Graphite900.copy(alpha = 0.94f),
            MenuHaze.copy(alpha = 0.78f),
            Graphite900
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppTopBar(title = stringResource(R.string.missions_title), onMenu = onMenu)

            if (state.cards.isEmpty()) {
                InlineNote(text = stringResource(R.string.missions_empty))
            } else {
                state.cards.forEach { card ->
                    ContractRow(card = card, onClaim = onClaim)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(R.string.missions_footer, state.cycle),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ContractRow(card: ContractCard, onClaim: (Int) -> Unit) {
    val stateText = when {
        card.claimed -> stringResource(R.string.state_mission_claimed)
        card.ready -> stringResource(R.string.state_mission_ready)
        else -> stringResource(R.string.state_mission_running)
    }
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .height(138.dp)
            .alpha(if (card.claimed) 0.45f else 1f)
            .semantics { stateDescription = stateText },
        radius = 18.dp,
        accent = if (card.ready) CraneAmber else Violet600
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(missionTitleRes(card.spec.id)),
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            MeterBar(
                label = stringResource(
                    R.string.mission_progress,
                    card.progress,
                    card.spec.target
                ),
                fraction = card.progress.toFloat() / card.spec.target.toFloat(),
                accent = if (card.ready) CraneAmber else Violet300,
                stateText = stateText,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.mission_reward, card.spec.reward),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                SecondaryButton(
                    text = if (card.claimed) {
                        stringResource(R.string.mission_claimed)
                    } else {
                        stringResource(R.string.mission_claim)
                    },
                    onClick = { onClaim(card.spec.id) },
                    enabled = card.ready,
                    accent = CraneAmber,
                    height = 48.dp,
                    modifier = Modifier.width(124.dp)
                )
            }
        }
    }
}
