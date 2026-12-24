package com.cogqisi0.camnik.presentation.menu

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cogqisi0.camnik.R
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
import com.cogqisi0.camnik.core.theme.Violet700
import com.cogqisi0.camnik.core.ui.AccentDot
import com.cogqisi0.camnik.core.ui.GlassPanel
import com.cogqisi0.camnik.core.ui.ScreenBackdrop
import com.cogqisi0.camnik.core.ui.StatEntry
import com.cogqisi0.camnik.core.ui.StatRow
import com.cogqisi0.camnik.core.ui.blueprintDrawable
import com.cogqisi0.camnik.core.ui.blueprintNameRes
import com.cogqisi0.camnik.core.ui.formatScore

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }

    MenuContent(
        state = state,
        onPlay = { onPlay(menuViewModel.resumeStageIndex()) },
        onLevels = onLevels,
        onCollection = onCollection,
        onMissions = onMissions,
        onTutorial = onTutorial,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onLevels: () -> Unit,
    onCollection: () -> Unit,
    onMissions: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    ScreenBackdrop(
        imageAlpha = 0.55f,
        gradient = listOf(
            Graphite900.copy(alpha = 0.92f),
            MenuHaze.copy(alpha = 0.72f),
            Graphite900.copy(alpha = 0.96f)
        ),
        glow = Brush.radialGradient(
            colors = listOf(CraneAmber.copy(alpha = 0.12f), Color.Transparent),
            radius = 560f
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.title_brand),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                RivetPill(value = state.rivets)
            }

            PlayTile(
                stage = state.unlockedStage,
                goalFloors = state.nextStageGoal,
                onPlay = onPlay
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoTile(
                    title = stringResource(R.string.route_levels),
                    value = stringResource(
                        R.string.tile_levels_value,
                        state.unlockedStage,
                        12
                    ),
                    accent = Violet600,
                    onClick = onLevels,
                    modifier = Modifier
                        .weight(1.4f)
                        .fillMaxHeight()
                ) {
                    StageStrip(stars = state.stageStars, unlocked = state.unlockedStage)
                }
                BentoTile(
                    title = stringResource(R.string.route_collection),
                    value = stringResource(blueprintNameRes(state.equippedBlueprint)),
                    accent = Violet300,
                    onClick = onCollection,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Image(
                        painter = painterResource(blueprintDrawable(state.equippedBlueprint)),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoTile(
                    title = stringResource(R.string.route_missions),
                    value = stringResource(
                        R.string.tile_missions_value,
                        state.missionsReady,
                        state.missionsTotal
                    ),
                    accent = if (state.missionsReady > 0) CraneAmber else Violet600,
                    onClick = onMissions,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                BentoTile(
                    title = stringResource(R.string.route_tutorial),
                    value = null,
                    accent = if (state.tutorialSeen) Violet600 else CraneAmber,
                    onClick = onTutorial,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                BentoTile(
                    title = stringResource(R.string.route_settings),
                    value = null,
                    accent = Violet600,
                    onClick = onSettings,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            StatRow(
                entries = listOf(
                    StatEntry(
                        label = stringResource(R.string.stat_best),
                        value = formatScore(state.bestScore),
                        accent = Violet300,
                        visible = state.bestScore > 0
                    ),
                    StatEntry(
                        label = stringResource(R.string.stat_stages),
                        value = state.stagesCleared.toString(),
                        accent = Violet600,
                        visible = state.stagesCleared > 0
                    ),
                    StatEntry(
                        label = stringResource(R.string.stat_stars),
                        value = state.totalStars.toString(),
                        accent = CraneAmber,
                        visible = state.totalStars > 0
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(R.string.disclaimer_home),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RivetPill(value: Int) {
    GlassPanel(
        modifier = Modifier
            .height(42.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        radius = 14.dp,
        elevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AccentDot(color = CraneAmber)
            Text(
                text = stringResource(R.string.rivets_label),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = value.toString(),
                style = NumberStyle,
                color = CraneAmber
            )
        }
    }
}

@Composable
private fun PlayTile(stage: Int, goalFloors: Int, onPlay: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 520f),
        label = "playPress"
    )
    val label = stringResource(R.string.play)
    Button(
        onClick = onPlay,
        interactionSource = interaction,
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { contentDescription = label }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(listOf(Violet600, Violet700))
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(66.dp)
                )
                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.menu_resume_line, stage, goalFloors),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD9D4FF)
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoTile(
    title: String,
    value: String?,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    decoration: (@Composable () -> Unit)? = null
) {
    GlassPanel(
        modifier = modifier
            .clickable(onClick = onClick)
            .semantics { contentDescription = title },
        radius = 18.dp,
        accent = accent
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary
            )
            if (value != null) {
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
            if (decoration != null) {
                Spacer(modifier = Modifier.height(8.dp))
                decoration()
            }
        }
    }
}

@Composable
private fun StageStrip(stars: List<Int>, unlocked: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (index in 0 until 12) {
            val earned = stars.getOrElse(index) { 0 }
            val color = when {
                earned > 0 -> CraneAmber
                index < unlocked -> Violet300
                else -> TextTertiary.copy(alpha = 0.45f)
            }
            Spacer(
                modifier = Modifier
                    .size(width = 6.dp, height = 10.dp)
                    .background(color, RoundedCornerShape(2.dp))
            )
        }
    }
}
