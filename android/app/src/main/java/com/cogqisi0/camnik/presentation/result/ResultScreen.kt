package com.cogqisi0.camnik.presentation.result

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cogqisi0.camnik.R
import com.cogqisi0.camnik.core.di.AppViewModelFactory
import com.cogqisi0.camnik.core.theme.CraneAmber
import com.cogqisi0.camnik.core.theme.EmberRed
import com.cogqisi0.camnik.core.theme.Graphite700
import com.cogqisi0.camnik.core.theme.Graphite900
import com.cogqisi0.camnik.core.theme.HairLine
import com.cogqisi0.camnik.core.theme.TextPrimary
import com.cogqisi0.camnik.core.theme.TextTertiary
import com.cogqisi0.camnik.core.theme.Violet300
import com.cogqisi0.camnik.core.theme.Violet600
import com.cogqisi0.camnik.core.ui.GlassPanel
import com.cogqisi0.camnik.core.ui.InlineNote
import com.cogqisi0.camnik.core.ui.PrimaryButton
import com.cogqisi0.camnik.core.ui.ScreenBackdrop
import com.cogqisi0.camnik.core.ui.SecondaryButton
import com.cogqisi0.camnik.core.ui.StarRow
import com.cogqisi0.camnik.core.ui.StatEntry
import com.cogqisi0.camnik.core.ui.StatRow
import com.cogqisi0.camnik.core.ui.formatScore
import com.cogqisi0.camnik.domain.model.FailReason
import com.cogqisi0.camnik.domain.model.StageOutcome

@Composable
fun ResultScreen(
    outcome: StageOutcome,
    hasNext: Boolean,
    onNextStage: () -> Unit,
    onAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val resultViewModel: ResultViewModel = viewModel(factory = AppViewModelFactory)
    val state by resultViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(outcome) {
        resultViewModel.refresh()
    }

    ResultContent(
        outcome = outcome,
        state = state,
        hasNext = hasNext,
        onNextStage = onNextStage,
        onAgain = onAgain,
        onMenu = onMenu
    )
}

@Composable
private fun ResultContent(
    outcome: StageOutcome,
    state: ResultUiState,
    hasNext: Boolean,
    onNextStage: () -> Unit,
    onAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val tone = if (outcome.cleared) Violet600 else EmberRed
    ScreenBackdrop(
        imageAlpha = 0.30f,
        gradient = if (outcome.cleared) {
            listOf(Graphite900, Color(0xFF1B1733), Graphite900)
        } else {
            listOf(Graphite900, Color(0xFF241316), Graphite900)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = headlineFor(outcome),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )

            TowerSilhouette(outcome = outcome)

            StarRow(filled = outcome.stars, modifier = Modifier)

            Text(
                text = stringResource(R.string.result_stars, outcome.stars),
                style = MaterialTheme.typography.labelSmall,
                color = CraneAmber
            )

            val entries = listOf(
                StatEntry(
                    label = stringResource(R.string.stat_score),
                    value = formatScore(outcome.score),
                    accent = Violet300,
                    visible = outcome.score > 0
                ),
                StatEntry(
                    label = stringResource(R.string.stat_floors),
                    value = outcome.floors.toString(),
                    accent = Violet600,
                    visible = outcome.floors > 0
                ),
                StatEntry(
                    label = stringResource(R.string.stat_streak),
                    value = outcome.bestStreak.toString(),
                    accent = CraneAmber,
                    visible = outcome.bestStreak > 0
                )
            )
            if (entries.count { it.visible } >= 2) {
                StatRow(entries = entries, modifier = Modifier.fillMaxWidth())
            } else {
                InlineNote(
                    text = stringResource(R.string.result_empty),
                    accent = TextTertiary
                )
            }

            if (outcome.rivets > 0) {
                Text(
                    text = stringResource(R.string.result_reward, outcome.rivets),
                    style = MaterialTheme.typography.labelLarge,
                    color = CraneAmber
                )
            }

            Text(
                text = stringResource(R.string.result_seed, outcome.seed),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )

            ProfileStrip(state = state, tone = tone)

            Spacer(modifier = Modifier.weight(1f))

            if (hasNext) {
                PrimaryButton(
                    text = stringResource(R.string.cta_next_stage),
                    onClick = onNextStage,
                    modifier = Modifier.fillMaxWidth()
                )
                SecondaryButton(
                    text = stringResource(R.string.cta_build_again),
                    onClick = onAgain,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                PrimaryButton(
                    text = stringResource(R.string.cta_build_again),
                    onClick = onAgain,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SecondaryButton(
                text = stringResource(R.string.cta_menu),
                onClick = onMenu,
                leading = painterResource(R.drawable.icon_home),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TowerSilhouette(outcome: StageOutcome) {
    val lean = if (outcome.cleared) 0f else 16f
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp),
        radius = 18.dp
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
                .graphicsLayer {
                    rotationZ = lean
                    transformOrigin = TransformOrigin(0.5f, 1f)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            val shown = outcome.floors.coerceIn(0, 5)
            for (index in 0 until shown) {
                Box(
                    modifier = Modifier
                        .width((118 - index * 8).dp)
                        .height(12.dp)
                        .background(
                            if (outcome.cleared) Violet600 else Graphite700,
                            RoundedCornerShape(3.dp)
                        )
                        .border(1.dp, HairLine, RoundedCornerShape(3.dp))
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun ProfileStrip(state: ResultUiState, tone: Color) {
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        radius = 12.dp,
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ProfileCell(
                label = stringResource(R.string.stat_best),
                value = formatScore(state.bestScore),
                accent = Violet300
            )
            ProfileCell(
                label = stringResource(R.string.rivets_label),
                value = state.rivets.toString(),
                accent = CraneAmber
            )
            ProfileCell(
                label = stringResource(R.string.stat_stars),
                value = state.totalStars.toString(),
                accent = tone
            )
        }
    }
}

@Composable
private fun ProfileCell(label: String, value: String, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextTertiary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = accent
        )
    }
}

@Composable
private fun headlineFor(outcome: StageOutcome): String = when {
    outcome.cleared -> stringResource(R.string.result_cleared)
    outcome.reason == FailReason.TILT -> stringResource(R.string.result_tilt)
    outcome.reason == FailReason.WEAK_FLOOR -> stringResource(R.string.result_weak)
    else -> stringResource(R.string.result_structure)
}
