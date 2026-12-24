package com.cogqisi0.camnik.core.config

object GameConfig {

    const val LOADER_DURATION_MS = 8000L

    const val STAGE_COUNT = 12
    const val LANE_COUNT = 5
    const val START_LANE = 2

    const val TICK_MS = 16L
    const val PUBLISH_INTERVAL_MS = 48
    const val PLATFORM_LANE_MS = 110
    const val SPAWN_GAP_MS = 420
    const val READY_DELAY_MS = 600
    const val READY_HOLD_MS = 18000
    const val RESOLVE_MS = 240
    const val FAST_DROP_MS = 300
    const val IDLE_BACKSTOP_MS = 95000

    const val TILT_LIMIT = 10
    const val COLLAPSE_LIMIT = 100
    const val MISS_COST = 9
    const val DROP_MISS_TILT = 3
    const val COUNTERWEIGHT_RELIEF = 3
    const val COUNTERWEIGHT_CHARGES = 3
    const val COUNTERWEIGHT_CHARGES_CROWN = 4

    const val WEAK_TIMER_MS = 8000
    const val WEAK_TIMER_LATTICE_MS = 10000
    const val WEAK_TIMEOUT_COLLAPSE = 25
    const val WEAK_TIMEOUT_FLOOR_LOSS = 2
    const val WEAK_TIMEOUT_TILT = 4
    const val WEAK_MIN_GAP = 4

    const val CLEAN_SCORE = 120
    const val EDGE_SCORE = 60
    const val REPAIR_SCORE = 150
    const val REPAIR_SCORE_LATTICE = 200
    const val CLEAR_BONUS_BASE = 500
    const val CLEAR_BONUS_PER_POINT = 5
    const val STREAK_STEP = 0.1f
    const val STREAK_CAP = 10
    const val FORECAST_OFF_MULTIPLIER = 1.15f

    const val VISIBLE_FLOORS = 9
    const val FLOOR_HEIGHT_DP = 16
    const val HINT_PLACEMENTS = 3

    const val SCHEDULE_ATTEMPTS = 20
    const val MISSION_SLOTS = 3
}
