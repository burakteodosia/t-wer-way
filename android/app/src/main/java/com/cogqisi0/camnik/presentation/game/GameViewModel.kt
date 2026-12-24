package com.cogqisi0.camnik.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.data.sample.SampleData
import com.cogqisi0.camnik.domain.model.BlueprintSpec
import com.cogqisi0.camnik.domain.model.ControlMode
import com.cogqisi0.camnik.domain.model.FailReason
import com.cogqisi0.camnik.domain.model.GameSettings
import com.cogqisi0.camnik.domain.model.LandingKind
import com.cogqisi0.camnik.domain.model.LandingRequest
import com.cogqisi0.camnik.domain.model.RoundTally
import com.cogqisi0.camnik.domain.model.StageDef
import com.cogqisi0.camnik.domain.model.StageSchedule
import com.cogqisi0.camnik.domain.repository.ProgressRepository
import com.cogqisi0.camnik.domain.repository.SettingsRepository
import com.cogqisi0.camnik.domain.usecase.BuildStageScheduleUseCase
import com.cogqisi0.camnik.domain.usecase.EvaluateStageUseCase
import com.cogqisi0.camnik.domain.usecase.ResolveLandingUseCase
import com.cogqisi0.camnik.domain.usecase.UpdateMissionsUseCase
import com.cogqisi0.camnik.domain.usecase.WindMath
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val buildSchedule: BuildStageScheduleUseCase,
    private val resolveLanding: ResolveLandingUseCase,
    private val evaluateStage: EvaluateStageUseCase,
    private val updateMissions: UpdateMissionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var loop: Job? = null

    private var stageIndex = 0
    private var attempt = 1
    private var stage: StageDef = SampleData.stage(0)
    private var schedule: StageSchedule = EMPTY_SCHEDULE
    private var blueprint: BlueprintSpec = SampleData.blueprint(1)
    private var settings: GameSettings = GameSettings()
    private var crackRandom: Random = Random(0)

    private var phase = GamePhase.READY
    private var elapsedMs = 0
    private var gapTimerMs = 0
    private var resolveTimerMs = 0
    private var publishDueMs = 0
    private var hasInput = false
    private var started = false

    private var sectionIndex = 0
    private var sectionActive = false
    private var sectionLane = GameConfig.START_LANE
    private var sectionWeight = 1
    private var sectionWind = 0
    private var sectionElapsed = 0
    private var sectionDuration = 1
    private var marksApplied = 0
    private var fastRelease = false

    private var platformLane = GameConfig.START_LANE.toFloat()
    private var targetLane = GameConfig.START_LANE

    private val floors = ArrayList<Int>()
    private var weakAbsIndex = -1
    private var weakRemainingMs = 0
    private var weakTotalMs = GameConfig.WEAK_TIMER_MS
    private var repairArmed = false
    private var weakFailure = false

    private var tilt = 0
    private var collapse = 0
    private var score = 0
    private var streak = 0
    private var bestStreak = 0
    private var counterCharges = GameConfig.COUNTERWEIGHT_CHARGES

    private var cleanCatches = 0
    private var repairs = 0
    private var counterweightsUsed = 0
    private var fastReleases = 0
    private var timeouts = 0

    private var lastGain = 0
    private var lastKind = LandingKind.CLEAN
    private var missTicket = 0
    private var catchTicket = 0
    private var paused = false

    fun startStage(index: Int, attemptNumber: Int) {
        loop?.cancel()
        loop = null

        stageIndex = index.coerceIn(0, GameConfig.STAGE_COUNT - 1)
        attempt = attemptNumber
        stage = SampleData.stage(stageIndex)
        settings = settingsRepository.load()
        val progress = progressRepository.load()
        blueprint = SampleData.blueprint(progress.equippedBlueprint)
        schedule = buildSchedule(stage, attempt)
        crackRandom = Random(schedule.seed + 7)

        phase = GamePhase.READY
        elapsedMs = 0
        gapTimerMs = GameConfig.READY_DELAY_MS
        resolveTimerMs = 0
        publishDueMs = 0
        hasInput = false
        started = true

        sectionIndex = 0
        sectionActive = false
        sectionLane = GameConfig.START_LANE
        sectionWeight = 1
        sectionWind = schedule.sections.firstOrNull()?.wind ?: 0
        sectionElapsed = 0
        sectionDuration = stage.fallMs
        marksApplied = 0
        fastRelease = false

        platformLane = GameConfig.START_LANE.toFloat()
        targetLane = GameConfig.START_LANE

        floors.clear()
        weakAbsIndex = -1
        weakRemainingMs = 0
        weakTotalMs = blueprint.repairTimerMs
        repairArmed = false
        weakFailure = false

        tilt = 0
        collapse = 0
        score = 0
        streak = 0
        bestStreak = 0
        counterCharges = blueprint.counterCharges

        cleanCatches = 0
        repairs = 0
        counterweightsUsed = 0
        fastReleases = 0
        timeouts = 0

        lastGain = 0
        lastKind = LandingKind.CLEAN
        missTicket = 0
        catchTicket = 0
        paused = false

        publish()
        runLoop()
    }

    fun onLaneSelected(lane: Int) {
        if (phase == GamePhase.FINISHED || paused) return
        if (settings.controlMode != ControlMode.LANE_SELECT) return
        targetLane = lane.coerceIn(0, GameConfig.LANE_COUNT - 1)
        registerInput()
    }

    fun onDragToFraction(fraction: Float) {
        if (phase == GamePhase.FINISHED || paused) return
        if (settings.controlMode != ControlMode.DRAG_PLATFORM) return
        val lane = (fraction * GameConfig.LANE_COUNT).toInt()
        targetLane = lane.coerceIn(0, GameConfig.LANE_COUNT - 1)
        platformLane = targetLane.toFloat()
        registerInput()
    }

    fun onDrop() {
        if (phase == GamePhase.FINISHED || paused) return
        registerInput()
        if (phase != GamePhase.FALLING || !sectionActive || fastRelease) return
        fastRelease = true
        marksApplied = schedule.windMarks.size
        sectionDuration = sectionElapsed + GameConfig.FAST_DROP_MS
        publish()
    }

    fun onCounterweight() {
        if (phase == GamePhase.FINISHED || paused) return
        registerInput()
        if (counterCharges <= 0 || tilt == 0) return
        counterCharges -= 1
        counterweightsUsed += 1
        tilt = decay(tilt, GameConfig.COUNTERWEIGHT_RELIEF)
        publish()
    }

    fun onRepair() {
        if (phase == GamePhase.FINISHED || paused) return
        registerInput()
        if (weakAbsIndex < 0 || repairArmed) return
        repairArmed = true
        publish()
    }

    fun openPause() {
        if (phase == GamePhase.FINISHED) return
        paused = true
        loop?.cancel()
        loop = null
        publish()
    }

    fun resumeGame() {
        if (phase == GamePhase.FINISHED || !paused) return
        paused = false
        publish()
        runLoop()
    }

    fun rebuild() {
        paused = false
        loop?.cancel()
        loop = null
        phase = GamePhase.FINISHED
        viewModelScope.launch { _events.send(GameEvent.Rebuild(stageIndex, attempt + 1)) }
    }

    fun leaveSite() {
        paused = false
        loop?.cancel()
        loop = null
        phase = GamePhase.FINISHED
        viewModelScope.launch { _events.send(GameEvent.Leave) }
    }

    fun leave(index: Int, attemptNumber: Int) {
        if (index != stageIndex || attemptNumber != attempt) return
        pause()
    }

    fun pause() {
        if (phase == GamePhase.FINISHED) return
        paused = true
        loop?.cancel()
        loop = null
    }

    private fun registerInput() {
        hasInput = true
    }

    private fun runLoop() {
        if (loop != null || phase == GamePhase.FINISHED || paused || !started) return
        loop = viewModelScope.launch {
            while (isActive) {
                delay(GameConfig.TICK_MS)
                tick()
            }
        }
    }

    private fun tick() {
        if (paused || phase == GamePhase.FINISHED) return
        val step = GameConfig.TICK_MS.toInt()
        elapsedMs += step

        when (phase) {
            GamePhase.READY -> {
                movePlatform(step)
                if (hasInput || elapsedMs >= GameConfig.READY_HOLD_MS) {
                    phase = GamePhase.GAP
                    gapTimerMs = GameConfig.READY_DELAY_MS
                    publish()
                    return
                }
                if (!hasInput) return
            }

            GamePhase.GAP -> {
                movePlatform(step)
                advanceWeak(step)
                if (phase == GamePhase.FINISHED) return
                gapTimerMs -= step
                if (gapTimerMs <= 0) spawnSection()
            }

            GamePhase.FALLING -> {
                movePlatform(step)
                advanceWeak(step)
                if (phase == GamePhase.FINISHED) return
                advanceSection(step)
            }

            GamePhase.RESOLVING -> {
                movePlatform(step)
                advanceWeak(step)
                if (phase == GamePhase.FINISHED) return
                resolveTimerMs -= step
                if (resolveTimerMs <= 0) afterResolve()
            }

            GamePhase.FINISHED -> return
        }

        if (!hasInput && elapsedMs >= GameConfig.IDLE_BACKSTOP_MS) {
            finish(false, FailReason.STRUCTURE)
            return
        }

        publishThrottled()
    }

    private fun movePlatform(step: Int) {
        val target = targetLane.toFloat()
        val delta = step.toFloat() / GameConfig.PLATFORM_LANE_MS
        platformLane = if (platformLane < target) {
            min(target, platformLane + delta)
        } else {
            max(target, platformLane - delta)
        }
    }

    private fun spawnSection() {
        if (schedule.sections.isEmpty()) return
        val plan = schedule.sections[sectionIndex % schedule.sections.size]
        sectionIndex += 1
        sectionLane = plan.spawnLane
        sectionWeight = plan.weight
        sectionWind = plan.wind
        sectionElapsed = 0
        sectionDuration = max(stage.fallMs, 200)
        marksApplied = 0
        fastRelease = false
        sectionActive = true
        phase = GamePhase.FALLING
        publish()
    }

    private fun advanceSection(step: Int) {
        if (!sectionActive) return
        sectionElapsed += step
        val progress = (sectionElapsed.toFloat() / sectionDuration).coerceIn(0f, 1f)
        val marks = schedule.windMarks
        val allowed = WindMath.shiftsFor(sectionWind, marks.size)
        while (marksApplied < marks.size && progress >= marks[marksApplied]) {
            if (marksApplied < allowed) {
                sectionLane = WindMath.step(sectionLane, sectionWind)
            }
            marksApplied += 1
        }
        if (progress >= 1f) land()
    }

    private fun land() {
        val platformSnap = platformLane.roundToInt().coerceIn(0, GameConfig.LANE_COUNT - 1)
        val result = resolveLanding(
            LandingRequest(
                sectionLane = sectionLane,
                platformLane = platformSnap,
                weight = sectionWeight,
                streak = streak,
                fastRelease = fastRelease,
                repairArmed = repairArmed,
                forecastOff = !settings.windForecast,
                blueprint = blueprint
            )
        )

        score += result.scoreGain
        collapse = (collapse + result.collapseDelta).coerceIn(0, 140)
        tilt = (tilt + result.tiltDelta).coerceIn(-14, 14)
        streak = result.newStreak
        bestStreak = max(bestStreak, streak)
        lastGain = result.scoreGain
        lastKind = result.kind

        when (result.kind) {
            LandingKind.CLEAN -> {
                tilt = decay(tilt, blueprint.cleanTiltDecay)
                floors.add(blueprint.id)
                cleanCatches += 1
                catchTicket += 1
                if (fastRelease) fastReleases += 1
            }

            LandingKind.EDGE -> {
                floors.add(blueprint.id)
                catchTicket += 1
                if (fastRelease) fastReleases += 1
            }

            LandingKind.REPAIR -> {
                tilt = decay(tilt, 2)
                weakAbsIndex = -1
                weakRemainingMs = 0
                repairArmed = false
                repairs += 1
                catchTicket += 1
                if (fastRelease) fastReleases += 1
            }

            LandingKind.MISS -> {
                missTicket += 1
            }
        }

        if (result.placesFloor) {
            maybeCrack()
        }

        sectionActive = false
        resolveTimerMs = GameConfig.RESOLVE_MS
        phase = GamePhase.RESOLVING
        publish()
    }

    private fun maybeCrack() {
        if (weakAbsIndex >= 0) return
        if (!schedule.crackPlacements.contains(floors.size)) return
        if (floors.size < 2) return
        weakAbsIndex = crackRandom.nextInt(0, floors.size)
        weakTotalMs = blueprint.repairTimerMs
        weakRemainingMs = weakTotalMs
    }

    private fun advanceWeak(step: Int) {
        if (weakAbsIndex < 0) return
        weakRemainingMs -= step
        if (weakRemainingMs > 0) return

        timeouts += 1
        collapse = (collapse + GameConfig.WEAK_TIMEOUT_COLLAPSE).coerceIn(0, 140)
        repeat(GameConfig.WEAK_TIMEOUT_FLOOR_LOSS) {
            if (floors.isNotEmpty()) floors.removeAt(floors.size - 1)
        }
        val direction = if (tilt == 0) 1 else if (tilt > 0) 1 else -1
        tilt = (tilt + GameConfig.WEAK_TIMEOUT_TILT * direction).coerceIn(-14, 14)
        weakAbsIndex = -1
        weakRemainingMs = 0
        repairArmed = false
        missTicket += 1
        weakFailure = abs(tilt) >= GameConfig.TILT_LIMIT || collapse >= GameConfig.COLLAPSE_LIMIT
        publish()
        checkEnding()
    }

    private fun afterResolve() {
        if (checkEnding()) return
        phase = GamePhase.GAP
        gapTimerMs = GameConfig.SPAWN_GAP_MS
        publish()
    }

    private fun checkEnding(): Boolean {
        if (abs(tilt) >= GameConfig.TILT_LIMIT) {
            finish(false, if (weakFailure) FailReason.WEAK_FLOOR else FailReason.TILT)
            return true
        }
        if (collapse >= GameConfig.COLLAPSE_LIMIT) {
            finish(false, if (weakFailure) FailReason.WEAK_FLOOR else FailReason.STRUCTURE)
            return true
        }
        if (floors.size >= stage.goalFloors) {
            finish(true, null)
            return true
        }
        return false
    }

    private fun finish(cleared: Boolean, reason: FailReason?) {
        if (phase == GamePhase.FINISHED) return
        phase = GamePhase.FINISHED
        loop?.cancel()
        loop = null
        if (cleared) tilt = 0

        val tally = RoundTally(
            floorsPlaced = floors.size,
            cleanCatches = cleanCatches,
            repairs = repairs,
            counterweightsUsed = counterweightsUsed,
            fastReleases = fastReleases,
            bestStreak = bestStreak,
            cleared = cleared,
            finalLean = tilt
        )
        val outcome = evaluateStage.outcome(
            stageIndex = stageIndex,
            cleared = cleared,
            reason = reason,
            rawScore = score,
            collapse = collapse.coerceIn(0, GameConfig.COLLAPSE_LIMIT),
            timeouts = timeouts,
            seed = schedule.seed,
            tally = tally
        )

        var progress = progressRepository.load()
        progress = evaluateStage.apply(progress, outcome, tally)
        progress = updateMissions.ensure(progress)
        progress = updateMissions.applyRound(progress, tally)
        progressRepository.save(progress)

        publish()
        val hasNext = cleared && stageIndex + 1 < GameConfig.STAGE_COUNT
        viewModelScope.launch { _events.send(GameEvent.Finished(outcome, hasNext)) }
    }

    private fun decay(value: Int, amount: Int): Int = when {
        value > 0 -> max(0, value - amount)
        value < 0 -> min(0, value + amount)
        else -> 0
    }

    private fun publishThrottled() {
        if (phase == GamePhase.READY && !hasInput) return
        publishDueMs -= GameConfig.TICK_MS.toInt()
        if (publishDueMs > 0) return
        publishDueMs = GameConfig.PUBLISH_INTERVAL_MS
        publish()
    }

    private fun publish() {
        val visible = if (floors.size <= GameConfig.VISIBLE_FLOORS) {
            floors.toList()
        } else {
            floors.subList(floors.size - GameConfig.VISIBLE_FLOORS, floors.size).toList()
        }
        val offset = floors.size - visible.size
        val weakVisible = if (weakAbsIndex >= offset) weakAbsIndex - offset else -1
        val progress = if (sectionActive) {
            (sectionElapsed.toFloat() / sectionDuration).coerceIn(0f, 1f)
        } else {
            0f
        }
        val forecast = WindMath.landingLane(sectionLane, sectionWind, schedule.windMarks.size)

        _state.value = GameUiState(
            stageNumber = stageIndex + 1,
            goalFloors = stage.goalFloors,
            placedFloors = floors.size,
            score = score,
            tilt = tilt,
            collapse = collapse.coerceIn(0, GameConfig.COLLAPSE_LIMIT),
            wind = sectionWind,
            windMarks = schedule.windMarks,
            phase = phase,
            sectionVisible = sectionActive,
            sectionLane = sectionLane,
            sectionProgress = progress,
            sectionWeight = sectionWeight,
            forecastLane = forecast,
            showForecast = settings.windForecast,
            platformLane = platformLane,
            blueprintId = blueprint.id,
            towerFloors = visible,
            weakVisibleIndex = weakVisible,
            weakFraction = if (weakTotalMs > 0) {
                (weakRemainingMs.toFloat() / weakTotalMs).coerceIn(0f, 1f)
            } else {
                0f
            },
            weakActive = weakAbsIndex >= 0,
            repairArmed = repairArmed,
            counterCharges = counterCharges,
            streak = streak,
            lastGain = lastGain,
            lastKind = lastKind,
            missTicket = missTicket,
            catchTicket = catchTicket,
            paused = paused,
            reducedMotion = settings.reducedMotion,
            highContrastLanes = settings.highContrastLanes,
            controlMode = settings.controlMode,
            hintVisible = floors.size < GameConfig.HINT_PLACEMENTS || weakAbsIndex >= 0,
            hintIsRepair = weakAbsIndex >= 0
        )
    }

    override fun onCleared() {
        loop?.cancel()
        loop = null
        super.onCleared()
    }

    private companion object {
        val EMPTY_SCHEDULE = StageSchedule(0, emptyList(), listOf(0.5f, 0.8f), emptySet(), true)
    }
}
