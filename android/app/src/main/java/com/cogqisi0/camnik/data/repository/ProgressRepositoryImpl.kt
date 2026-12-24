package com.cogqisi0.camnik.data.repository

import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.data.local.SkylinePreferences
import com.cogqisi0.camnik.domain.model.MissionState
import com.cogqisi0.camnik.domain.model.PlayerProgress
import com.cogqisi0.camnik.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val storage: SkylinePreferences) : ProgressRepository {

    override fun load(): PlayerProgress {
        val stars = decodeInts(
            storage.text(SkylinePreferences.KEY_STAGE_STARS, ""),
            GameConfig.STAGE_COUNT
        )
        val unlockedBlueprints = decodeInts(
            storage.text(SkylinePreferences.KEY_BLUEPRINTS, "1"),
            0
        ).toMutableSet()
        unlockedBlueprints.add(1)

        val ids = decodeInts(storage.text(SkylinePreferences.KEY_MISSION_IDS, ""), 0)
        val values = decodeInts(storage.text(SkylinePreferences.KEY_MISSION_PROGRESS, ""), 0)
        val claimed = decodeInts(storage.text(SkylinePreferences.KEY_MISSION_CLAIMED, ""), 0)
        val missions = ids.mapIndexed { index, id ->
            MissionState(
                id = id,
                progress = values.getOrElse(index) { 0 },
                claimed = claimed.getOrElse(index) { 0 } == 1
            )
        }

        return PlayerProgress(
            bestScore = storage.int(SkylinePreferences.KEY_BEST_SCORE, 0),
            totalFloors = storage.int(SkylinePreferences.KEY_TOTAL_FLOORS, 0),
            rivets = storage.int(SkylinePreferences.KEY_RIVETS, 0),
            unlockedStage = storage.int(SkylinePreferences.KEY_UNLOCKED_STAGE, 1),
            stageStars = stars,
            blueprintsUnlocked = unlockedBlueprints,
            equippedBlueprint = storage.int(SkylinePreferences.KEY_EQUIPPED, 1),
            tutorialSeen = storage.bool(SkylinePreferences.KEY_TUTORIAL_SEEN, false),
            missionCycle = storage.int(SkylinePreferences.KEY_MISSION_CYCLE, 1),
            missions = missions,
            totalRepairs = storage.int(SkylinePreferences.KEY_TOTAL_REPAIRS, 0),
            totalCounterweights = storage.int(SkylinePreferences.KEY_TOTAL_COUNTERWEIGHTS, 0),
            totalFastReleases = storage.int(SkylinePreferences.KEY_TOTAL_FAST, 0),
            stagesCleared = storage.int(SkylinePreferences.KEY_STAGES_CLEARED, 0)
        )
    }

    override fun save(progress: PlayerProgress) {
        storage.putInt(SkylinePreferences.KEY_BEST_SCORE, progress.bestScore)
        storage.putInt(SkylinePreferences.KEY_TOTAL_FLOORS, progress.totalFloors)
        storage.putInt(SkylinePreferences.KEY_RIVETS, progress.rivets)
        storage.putInt(SkylinePreferences.KEY_UNLOCKED_STAGE, progress.unlockedStage)
        storage.putText(SkylinePreferences.KEY_STAGE_STARS, encodeInts(progress.stageStars))
        storage.putText(
            SkylinePreferences.KEY_BLUEPRINTS,
            encodeInts(progress.blueprintsUnlocked.sorted())
        )
        storage.putInt(SkylinePreferences.KEY_EQUIPPED, progress.equippedBlueprint)
        storage.putBool(SkylinePreferences.KEY_TUTORIAL_SEEN, progress.tutorialSeen)
        storage.putInt(SkylinePreferences.KEY_TOTAL_REPAIRS, progress.totalRepairs)
        storage.putInt(SkylinePreferences.KEY_TOTAL_COUNTERWEIGHTS, progress.totalCounterweights)
        storage.putInt(SkylinePreferences.KEY_TOTAL_FAST, progress.totalFastReleases)
        storage.putInt(SkylinePreferences.KEY_STAGES_CLEARED, progress.stagesCleared)
        saveMissions(progress.missionCycle, progress.missions)
    }

    override fun markTutorialSeen() {
        storage.putBool(SkylinePreferences.KEY_TUTORIAL_SEEN, true)
    }

    override fun equipBlueprint(id: Int) {
        storage.putInt(SkylinePreferences.KEY_EQUIPPED, id)
    }

    override fun saveMissions(cycle: Int, missions: List<MissionState>) {
        storage.putInt(SkylinePreferences.KEY_MISSION_CYCLE, cycle)
        storage.putText(SkylinePreferences.KEY_MISSION_IDS, encodeInts(missions.map { it.id }))
        storage.putText(
            SkylinePreferences.KEY_MISSION_PROGRESS,
            encodeInts(missions.map { it.progress })
        )
        storage.putText(
            SkylinePreferences.KEY_MISSION_CLAIMED,
            encodeInts(missions.map { if (it.claimed) 1 else 0 })
        )
    }

    override fun reset() {
        storage.clear()
    }

    private fun encodeInts(values: List<Int>): String = values.joinToString(SEPARATOR)

    private fun decodeInts(raw: String, padTo: Int): List<Int> {
        val parsed = raw.split(SEPARATOR)
            .mapNotNull { it.trim().toIntOrNull() }
            .toMutableList()
        while (parsed.size < padTo) {
            parsed.add(0)
        }
        return parsed
    }

    private companion object {
        const val SEPARATOR = ","
    }
}
