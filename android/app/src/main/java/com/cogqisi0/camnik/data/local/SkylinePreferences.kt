package com.cogqisi0.camnik.data.local

import android.content.Context
import android.content.SharedPreferences

class SkylinePreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun int(key: String, fallback: Int): Int = store.getInt(key, fallback)

    fun putInt(key: String, value: Int) {
        store.edit().putInt(key, value).apply()
    }

    fun bool(key: String, fallback: Boolean): Boolean = store.getBoolean(key, fallback)

    fun putBool(key: String, value: Boolean) {
        store.edit().putBoolean(key, value).apply()
    }

    fun text(key: String, fallback: String): String = store.getString(key, fallback) ?: fallback

    fun putText(key: String, value: String) {
        store.edit().putString(key, value).apply()
    }

    fun clear() {
        store.edit().clear().apply()
    }

    companion object {
        const val FILE_NAME = "skyline_prefs"

        const val KEY_BEST_SCORE = "bestScore"
        const val KEY_TOTAL_FLOORS = "totalFloors"
        const val KEY_RIVETS = "rivets"
        const val KEY_UNLOCKED_STAGE = "unlockedStage"
        const val KEY_STAGE_STARS = "stageStars"
        const val KEY_BLUEPRINTS = "blueprintsUnlocked"
        const val KEY_EQUIPPED = "equippedBlueprint"
        const val KEY_TUTORIAL_SEEN = "tutorialSeen"
        const val KEY_MISSION_CYCLE = "missionCycle"
        const val KEY_MISSION_IDS = "missionIds"
        const val KEY_MISSION_PROGRESS = "missionProgress"
        const val KEY_MISSION_CLAIMED = "missionClaimed"
        const val KEY_TOTAL_REPAIRS = "totalRepairs"
        const val KEY_TOTAL_COUNTERWEIGHTS = "totalCounterweights"
        const val KEY_TOTAL_FAST = "totalFastReleases"
        const val KEY_STAGES_CLEARED = "stagesCleared"

        const val KEY_CONTROL_MODE = "controlMode"
        const val KEY_WIND_FORECAST = "windForecast"
        const val KEY_REDUCED_MOTION = "reducedMotion"
        const val KEY_HIGH_CONTRAST = "highContrastLanes"
    }
}
