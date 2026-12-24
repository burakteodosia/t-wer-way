package com.cogqisi0.camnik.presentation.levelmap

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cogqisi0.camnik.R
import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.core.di.AppViewModelFactory
import com.cogqisi0.camnik.core.theme.CraneAmber
import com.cogqisi0.camnik.core.theme.Graphite900
import com.cogqisi0.camnik.core.theme.MenuHaze
import com.cogqisi0.camnik.core.theme.NumberStyle
import com.cogqisi0.camnik.core.theme.TextPrimary
import com.cogqisi0.camnik.core.theme.TextSecondary
import com.cogqisi0.camnik.core.theme.TextTertiary
import com.cogqisi0.camnik.core.theme.Violet300
import com.cogqisi0.camnik.core.theme.Violet600
import com.cogqisi0.camnik.core.ui.AppTopBar
import com.cogqisi0.camnik.core.ui.GlassPanel
import com.cogqisi0.camnik.core.ui.InlineNote
import com.cogqisi0.camnik.core.ui.ScreenBackdrop
import com.cogqisi0.camnik.core.ui.StarRow

@Composable
fun LevelMapPanel(onStage: (Int) -> Unit, onMenu: () -> Unit) {
    val levelMapViewModel: LevelMapViewModel = viewModel(factory = AppViewModelFactory)
    val state by levelMapViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        levelMapViewModel.refresh()
    }

    LevelMapContent(
        state = state,
        onStage = onStage,
        onLocked = { levelMapViewModel.onLockedTile() },
        onMenu = onMenu
    )
}

@Composable
private fun LevelMapContent(
    state: LevelMapUiState,
    onStage: (Int) -> Unit,
    onLocked: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AppTopBar(title = stringResource(R.string.levelmap_title), onMenu = onMenu)

            for (rowIndex in 0 until 4) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (column in 0 until 3) {
                        val index = rowIndex * 3 + column
                        val tile = state.tiles.getOrNull(index)
                        if (tile == null) {
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            StageCell(
                                tile = tile,
                                onStage = onStage,
                                onLocked = onLocked,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (state.noteStage > 0) {
                InlineNote(
                    text = stringResource(R.string.levelmap_locked_note, state.noteStage)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(
                    R.string.levelmap_footer,
                    state.unlockedStage,
                    GameConfig.STAGE_COUNT,
                    state.totalStars
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StageCell(
    tile: StageTile,
    onStage: (Int) -> Unit,
    onLocked: () -> Unit,
    modifier: Modifier
) {
    val label = stringResource(R.string.levelmap_number, tile.index + 1)
    val state = if (tile.unlocked) {
        stringResource(R.string.state_stage_open, tile.stars)
    } else {
        stringResource(R.string.state_stage_locked)
    }
    GlassPanel(
        modifier = modifier
            .height(96.dp)
            .clickable { if (tile.unlocked) onStage(tile.index) else onLocked() }
            .semantics {
                contentDescription = label
                stateDescription = state
            },
        radius = 16.dp,
        accent = if (tile.unlocked) Violet600 else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = NumberStyle,
                color = if (tile.unlocked) TextPrimary else TextTertiary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(R.string.levelmap_goal, tile.goalFloors),
                style = MaterialTheme.typography.labelSmall,
                color = if (tile.unlocked) TextSecondary else TextTertiary
            )
            if (tile.unlocked) {
                Spacer(modifier = Modifier.height(5.dp))
                StarRow(filled = tile.stars, starSize = 11.dp, gap = 4.dp)
            } else {
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = stringResource(R.string.state_blueprint_locked),
                    style = MaterialTheme.typography.labelSmall,
                    color = Violet300.copy(alpha = 0.5f)
                )
            }
        }
    }
}
