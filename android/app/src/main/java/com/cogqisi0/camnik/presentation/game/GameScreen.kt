package com.cogqisi0.camnik.presentation.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cogqisi0.camnik.R
import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.core.di.AppViewModelFactory
import com.cogqisi0.camnik.core.theme.CraneAmber
import com.cogqisi0.camnik.core.theme.EmberRed
import com.cogqisi0.camnik.core.theme.Graphite800
import com.cogqisi0.camnik.core.theme.HairLine
import com.cogqisi0.camnik.core.theme.HairLineBright
import com.cogqisi0.camnik.core.theme.NumberStyle
import com.cogqisi0.camnik.core.theme.ShaftDeep
import com.cogqisi0.camnik.core.theme.ShaftMid
import com.cogqisi0.camnik.core.theme.TextPrimary
import com.cogqisi0.camnik.core.theme.TextSecondary
import com.cogqisi0.camnik.core.theme.TextTertiary
import com.cogqisi0.camnik.core.theme.Violet300
import com.cogqisi0.camnik.core.theme.Violet600
import com.cogqisi0.camnik.core.ui.GlassPanel
import com.cogqisi0.camnik.core.ui.MeterBar
import com.cogqisi0.camnik.core.ui.PrimaryButton
import com.cogqisi0.camnik.core.ui.ScreenBackdrop
import com.cogqisi0.camnik.core.ui.SecondaryButton
import com.cogqisi0.camnik.core.ui.blueprintDrawable
import com.cogqisi0.camnik.core.ui.formatScore
import com.cogqisi0.camnik.domain.model.ControlMode
import com.cogqisi0.camnik.domain.model.LandingKind
import com.cogqisi0.camnik.domain.model.StageOutcome
import com.cogqisi0.camnik.presentation.dialog.PauseDialog
import kotlin.math.abs

private val PLATFORM_FROM_BOTTOM = 168.dp
private val PLATFORM_HEIGHT = 14.dp
private val SECTION_HEIGHT = 22.dp
private val FLOOR_HEIGHT = GameConfig.FLOOR_HEIGHT_DP.dp

@Composable
fun GameScreen(
    stageIndex: Int,
    attempt: Int,
    onFinished: (StageOutcome, Boolean) -> Unit,
    onRebuild: (Int, Int) -> Unit,
    onLeave: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(stageIndex, attempt) {
        gameViewModel.startStage(stageIndex, attempt)
    }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onFinished(event.outcome, event.hasNext)
                is GameEvent.Rebuild -> onRebuild(event.stageIndex, event.attempt)
                is GameEvent.Leave -> onLeave()
            }
        }
    }

    DisposableEffect(stageIndex, attempt) {
        onDispose { gameViewModel.leave(stageIndex, attempt) }
    }

    BackHandler(enabled = true) {
        if (state.paused) gameViewModel.leaveSite() else gameViewModel.openPause()
    }

    GameContent(
        state = state,
        onLane = { lane -> gameViewModel.onLaneSelected(lane) },
        onDragFraction = { fraction -> gameViewModel.onDragToFraction(fraction) },
        onDrop = { gameViewModel.onDrop() },
        onCounter = { gameViewModel.onCounterweight() },
        onRepair = { gameViewModel.onRepair() },
        onPause = { gameViewModel.openPause() },
        onResume = { gameViewModel.resumeGame() },
        onRebuildRound = { gameViewModel.rebuild() },
        onLeaveSite = { gameViewModel.leaveSite() }
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onLane: (Int) -> Unit,
    onDragFraction: (Float) -> Unit,
    onDrop: () -> Unit,
    onCounter: () -> Unit,
    onRepair: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRebuildRound: () -> Unit,
    onLeaveSite: () -> Unit
) {
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.missTicket, state.reducedMotion) {
        if (state.missTicket > 0 && !state.reducedMotion) {
            shake.animateTo(1f, tween(90))
            shake.animateTo(-1f, tween(90))
            shake.animateTo(0f, tween(90))
        }
    }

    ScreenBackdrop(
        imageAlpha = 0.40f,
        gradient = listOf(ShaftDeep, ShaftMid, Color(0xFF0D0D14))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(state = state, onPause = onPause)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MeterBar(
                    label = stringResource(R.string.meter_balance),
                    fraction = state.tilt / GameConfig.TILT_LIMIT.toFloat(),
                    accent = leanColor(state.tilt),
                    stateText = leanState(state.tilt),
                    centreZero = true,
                    modifier = Modifier.weight(1f)
                )
                MeterBar(
                    label = stringResource(R.string.meter_structure),
                    fraction = 1f - state.collapse / GameConfig.COLLAPSE_LIMIT.toFloat(),
                    accent = structureColor(state.collapse),
                    stateText = stringResource(
                        R.string.state_structure,
                        GameConfig.COLLAPSE_LIMIT - state.collapse
                    ),
                    modifier = Modifier.weight(1f)
                )
                WindGauge(wind = state.wind)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .graphicsLayer { translationX = shake.value * 16f }
            ) {
                Shaft(
                    state = state,
                    onLane = onLane,
                    onDragFraction = onDragFraction
                )
            }

            Spacer(modifier = Modifier.height(116.dp))
        }

        if (state.hintVisible) {
            Text(
                text = hintText(state),
                style = MaterialTheme.typography.labelSmall,
                color = CraneAmber,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 110.dp)
            )
        }

        ControlBar(
            state = state,
            onDrop = onDrop,
            onCounter = onCounter,
            onRepair = onRepair,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        )

        if (state.paused) {
            PauseDialog(
                onResume = onResume,
                onRebuild = onRebuildRound,
                onLeave = onLeaveSite
            )
        }
    }
}

@Composable
private fun GameHeader(state: GameUiState, onPause: () -> Unit) {
    val pauseLabel = stringResource(R.string.cd_pause)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .background(Graphite800.copy(alpha = 0.86f))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onPause)
                .semantics { contentDescription = pauseLabel },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            Text(
                text = stringResource(R.string.game_stage, state.stageNumber),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = stringResource(
                    R.string.game_floors,
                    state.placedFloors,
                    state.goalFloors
                ),
                style = NumberStyle,
                color = TextPrimary
            )
        }

        Text(
            text = formatScore(state.score),
            style = NumberStyle,
            color = CraneAmber,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

@Composable
private fun WindGauge(wind: Int) {
    val description = when {
        wind == 0 -> stringResource(R.string.cd_wind_calm)
        wind > 0 -> stringResource(R.string.cd_wind_right, wind)
        else -> stringResource(R.string.cd_wind_left, abs(wind))
    }
    GlassPanel(
        modifier = Modifier
            .width(74.dp)
            .height(50.dp)
            .semantics { contentDescription = description },
        radius = 12.dp,
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.wind_label),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val centreY = size.height / 2f
                val span = (abs(wind).coerceAtMost(2) / 2f) * (size.width * 0.42f)
                val direction = if (wind >= 0) 1f else -1f
                val startX = size.width / 2f - direction * span
                val endX = size.width / 2f + direction * span
                drawLine(
                    color = if (wind == 0) TextTertiary else CraneAmber,
                    start = Offset(startX, centreY),
                    end = Offset(endX, centreY),
                    strokeWidth = 4f
                )
                if (wind != 0) {
                    drawLine(
                        color = CraneAmber,
                        start = Offset(endX, centreY),
                        end = Offset(endX - direction * 7f, centreY - 6f),
                        strokeWidth = 4f
                    )
                    drawLine(
                        color = CraneAmber,
                        start = Offset(endX, centreY),
                        end = Offset(endX - direction * 7f, centreY + 6f),
                        strokeWidth = 4f
                    )
                }
            }
        }
    }
}

@Composable
private fun Shaft(
    state: GameUiState,
    onLane: (Int) -> Unit,
    onDragFraction: (Float) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columnWidth: Dp = minOf(maxWidth - 32.dp, 360.dp)
        val laneWidth: Dp = columnWidth / GameConfig.LANE_COUNT
        val shaftHeight: Dp = maxHeight
        val travel: Dp = shaftHeight - PLATFORM_FROM_BOTTOM - PLATFORM_HEIGHT - SECTION_HEIGHT
        val laneGuideAlpha = if (state.highContrastLanes) 0.60f else 0.14f

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .width(columnWidth)
                .fillMaxHeight()
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = size.width / GameConfig.LANE_COUNT
                for (index in 1 until GameConfig.LANE_COUNT) {
                    drawLine(
                        color = Color.White.copy(alpha = laneGuideAlpha),
                        start = Offset(step * index, 0f),
                        end = Offset(step * index, size.height),
                        strokeWidth = 2f
                    )
                }
                state.windMarks.forEach { mark ->
                    val y = size.height * mark * 0.72f
                    drawLine(
                        color = CraneAmber.copy(alpha = 0.35f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 2f
                    )
                }
            }

            Tower(
                state = state,
                laneWidth = laneWidth,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(
                        x = laneWidth * state.platformLane + 2.dp,
                        y = -PLATFORM_FROM_BOTTOM
                    )
                    .width(laneWidth - 4.dp)
                    .height(PLATFORM_HEIGHT)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.horizontalGradient(listOf(Violet600, Violet300)))
            )

            if (state.sectionVisible) {
                Image(
                    painter = painterResource(blueprintDrawable(state.blueprintId)),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(
                            x = laneWidth * state.sectionLane.toFloat() + 5.dp,
                            y = travel * state.sectionProgress
                        )
                        .width(laneWidth - 10.dp)
                        .height(SECTION_HEIGHT)
                )
                if (state.showForecast) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(
                                x = laneWidth * state.forecastLane.toFloat() + 5.dp,
                                y = -(PLATFORM_FROM_BOTTOM + PLATFORM_HEIGHT + 6.dp)
                            )
                            .width(laneWidth - 10.dp)
                            .height(3.dp)
                            .background(CraneAmber.copy(alpha = 0.55f))
                    )
                }
            }

            if (state.phase == GamePhase.RESOLVING && state.lastGain > 0) {
                Text(
                    text = formatScore(state.lastGain),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (state.lastKind == LandingKind.CLEAN) Violet300 else CraneAmber,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = -(PLATFORM_FROM_BOTTOM + 28.dp))
                )
            }

            if (state.controlMode == ControlMode.DRAG_PLATFORM) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(state.controlMode) {
                            detectHorizontalDragGestures { change, _ ->
                                val width = size.width.toFloat()
                                if (width > 0f) {
                                    onDragFraction((change.position.x / width).coerceIn(0f, 1f))
                                }
                            }
                        }
                )
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    for (lane in 0 until GameConfig.LANE_COUNT) {
                        LaneTarget(
                            lane = lane,
                            onLane = onLane,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LaneTarget(lane: Int, onLane: (Int) -> Unit, modifier: Modifier) {
    val label = stringResource(R.string.cd_lane, lane + 1)
    Box(
        modifier = modifier
            .clickable { onLane(lane) }
            .semantics { contentDescription = label }
    )
}

@Composable
private fun Tower(state: GameUiState, laneWidth: Dp, modifier: Modifier) {
    val floorWidth = laneWidth * 3
    val weakReversed = if (state.weakVisibleIndex >= 0) {
        state.towerFloors.size - 1 - state.weakVisibleIndex
    } else {
        -1
    }
    Column(
        modifier = modifier.graphicsLayer {
            rotationZ = state.tilt * 0.9f
            transformOrigin = TransformOrigin(0.5f, 1f)
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        state.towerFloors.reversed().forEachIndexed { index, blueprintId ->
            val weak = index == weakReversed
            Box(
                modifier = Modifier
                    .width(floorWidth)
                    .height(FLOOR_HEIGHT)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Graphite800)
                    .then(
                        if (weak) {
                            Modifier.border(2.dp, CraneAmber, RoundedCornerShape(4.dp))
                        } else {
                            Modifier.border(1.dp, HairLine, RoundedCornerShape(4.dp))
                        }
                    )
            ) {
                Image(
                    painter = painterResource(blueprintDrawable(blueprintId)),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.92f,
                    modifier = Modifier.fillMaxSize()
                )
                if (weak) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawLine(
                            color = CraneAmber,
                            start = Offset(size.width * 0.3f, 0f),
                            end = Offset(size.width * 0.45f, size.height),
                            strokeWidth = 3f
                        )
                        drawRect(
                            color = CraneAmber.copy(alpha = 0.18f),
                            size = Size(size.width * state.weakFraction, size.height)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(1.dp))
        }
    }
}

@Composable
private fun ControlBar(
    state: GameUiState,
    onDrop: () -> Unit,
    onCounter: () -> Unit,
    onRepair: () -> Unit,
    modifier: Modifier = Modifier
) {
    val counterState = stringResource(R.string.state_counter_charges, state.counterCharges)
    val repairState = if (state.repairArmed) {
        stringResource(R.string.state_repair_armed)
    } else if (state.weakActive) {
        stringResource(R.string.state_weak_floor)
    } else {
        stringResource(R.string.state_no_weak_floor)
    }
    GlassPanel(
        modifier = modifier.fillMaxWidth(),
        radius = 24.dp,
        fill = Graphite800.copy(alpha = 0.92f),
        elevation = 18.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PrimaryButton(
                text = stringResource(R.string.action_drop),
                onClick = onDrop,
                enabled = state.phase != GamePhase.FINISHED && !state.paused,
                height = 54.dp,
                modifier = Modifier.weight(1f)
            )
            Box(modifier = Modifier.weight(1f)) {
                SecondaryButton(
                    text = stringResource(R.string.action_counter),
                    onClick = onCounter,
                    enabled = state.counterCharges > 0,
                    accent = CraneAmber,
                    height = 54.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { stateDescription = counterState }
                )
                if (state.counterCharges > 0) {
                    Text(
                        text = stringResource(R.string.counter_badge, state.counterCharges),
                        style = MaterialTheme.typography.labelSmall,
                        color = CraneAmber,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 8.dp, top = 4.dp)
                    )
                }
            }
            SecondaryButton(
                text = stringResource(R.string.action_repair),
                onClick = onRepair,
                enabled = state.weakActive && !state.repairArmed,
                accent = if (state.weakActive) CraneAmber else HairLineBright,
                height = 54.dp,
                modifier = Modifier
                    .weight(1f)
                    .semantics { stateDescription = repairState }
            )
        }
    }
}

@Composable
private fun hintText(state: GameUiState): String = when {
    state.hintIsRepair -> stringResource(R.string.hint_repair)
    state.controlMode == ControlMode.DRAG_PLATFORM -> stringResource(R.string.hint_drag)
    else -> stringResource(R.string.hint_lane)
}

private fun leanColor(tilt: Int): Color = when {
    abs(tilt) >= 8 -> EmberRed
    abs(tilt) >= 5 -> CraneAmber
    else -> Violet600
}

private fun structureColor(collapse: Int): Color = when {
    collapse > 80 -> EmberRed
    collapse > 55 -> CraneAmber
    else -> Violet600
}

@Composable
private fun leanState(tilt: Int): String = when {
    tilt == 0 -> stringResource(R.string.state_balance_level)
    tilt < 0 -> stringResource(R.string.state_balance_left, abs(tilt))
    else -> stringResource(R.string.state_balance_right, tilt)
}
