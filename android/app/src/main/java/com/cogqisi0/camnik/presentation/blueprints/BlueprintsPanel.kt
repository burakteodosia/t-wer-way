package com.cogqisi0.camnik.presentation.blueprints

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cogqisi0.camnik.R
import com.cogqisi0.camnik.core.di.AppViewModelFactory
import com.cogqisi0.camnik.core.theme.Graphite900
import com.cogqisi0.camnik.core.theme.MenuHaze
import com.cogqisi0.camnik.core.theme.TextTertiary
import com.cogqisi0.camnik.core.ui.AppTopBar
import com.cogqisi0.camnik.core.ui.BlueprintTile
import com.cogqisi0.camnik.core.ui.InlineNote
import com.cogqisi0.camnik.core.ui.ScreenBackdrop
import com.cogqisi0.camnik.core.ui.blueprintNameRes
import com.cogqisi0.camnik.core.ui.blueprintPassiveRes

@Composable
fun BlueprintsPanel(onMenu: () -> Unit) {
    val blueprintsViewModel: BlueprintsViewModel = viewModel(factory = AppViewModelFactory)
    val state by blueprintsViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        blueprintsViewModel.refresh()
    }

    BlueprintsContent(
        state = state,
        onTile = { id -> blueprintsViewModel.onTile(id) },
        onMenu = onMenu
    )
}

@Composable
private fun BlueprintsContent(
    state: BlueprintsUiState,
    onTile: (Int) -> Unit,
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
            AppTopBar(title = stringResource(R.string.blueprints_title), onMenu = onMenu)

            for (rowIndex in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (column in 0 until 2) {
                        val index = rowIndex * 2 + column
                        val entry = state.entries.getOrNull(index)
                        if (entry == null) {
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            BlueprintTile(
                                blueprintId = entry.spec.id,
                                name = stringResource(blueprintNameRes(entry.spec.id)),
                                passive = stringResource(blueprintPassiveRes(entry.spec.id)),
                                costText = if (entry.spec.starCost > 0) {
                                    stringResource(
                                        R.string.blueprint_cost_stars,
                                        entry.spec.rivetCost,
                                        entry.spec.starCost
                                    )
                                } else {
                                    stringResource(
                                        R.string.blueprint_cost,
                                        entry.spec.rivetCost
                                    )
                                },
                                owned = entry.owned,
                                equipped = entry.equipped,
                                affordable = entry.affordable,
                                stateText = when {
                                    entry.equipped ->
                                        stringResource(R.string.state_blueprint_equipped)
                                    entry.owned ->
                                        stringResource(R.string.state_blueprint_owned)
                                    else ->
                                        stringResource(R.string.state_blueprint_locked)
                                },
                                ribbonText = if (entry.equipped) {
                                    stringResource(R.string.blueprint_equipped)
                                } else {
                                    stringResource(R.string.blueprint_unlock)
                                },
                                onTap = { onTile(entry.spec.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            when (state.note) {
                BlueprintNote.NEEDS_RIVETS -> InlineNote(
                    text = stringResource(R.string.blueprint_note_poor)
                )
                BlueprintNote.NEEDS_STARS -> InlineNote(
                    text = stringResource(R.string.blueprint_note_stars)
                )
                BlueprintNote.NONE -> Spacer(modifier = Modifier.fillMaxWidth())
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(R.string.blueprints_footer),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
