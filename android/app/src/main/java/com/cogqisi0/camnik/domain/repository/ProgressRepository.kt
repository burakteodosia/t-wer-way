package com.cogqisi0.camnik.domain.repository

import com.cogqisi0.camnik.domain.model.MissionState
import com.cogqisi0.camnik.domain.model.PlayerProgress

interface ProgressRepository {

    fun load(): PlayerProgress

    fun save(progress: PlayerProgress)

    fun markTutorialSeen()

    fun equipBlueprint(id: Int)

    fun saveMissions(cycle: Int, missions: List<MissionState>)

    fun reset()
}
