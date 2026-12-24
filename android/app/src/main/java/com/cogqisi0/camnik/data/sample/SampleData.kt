package com.cogqisi0.camnik.data.sample

import com.cogqisi0.camnik.core.config.GameConfig
import com.cogqisi0.camnik.domain.model.BlueprintSpec
import com.cogqisi0.camnik.domain.model.MissionKind
import com.cogqisi0.camnik.domain.model.MissionSpec
import com.cogqisi0.camnik.domain.model.SectionPlan
import com.cogqisi0.camnik.domain.model.StageDef

object SampleData {

    val stages: List<StageDef> = listOf(
        StageDef(0, 9, 2200, 1, 2, 1, 0),
        StageDef(1, 10, 2140, 1, 2, 1, 10),
        StageDef(2, 11, 2080, 1, 2, 2, 15),
        StageDef(3, 12, 2020, 2, 2, 2, 20),
        StageDef(4, 13, 1960, 2, 2, 2, 25),
        StageDef(5, 14, 1900, 2, 2, 3, 30),
        StageDef(6, 15, 1840, 2, 2, 3, 35),
        StageDef(7, 16, 1700, 2, 3, 3, 40),
        StageDef(8, 17, 1600, 2, 3, 4, 45),
        StageDef(9, 18, 1500, 2, 3, 4, 50),
        StageDef(10, 19, 1380, 2, 3, 4, 55),
        StageDef(11, 20, 1200, 2, 3, 5, 60)
    )

    val blueprints: List<BlueprintSpec> = listOf(
        BlueprintSpec(
            id = 1,
            rivetCost = 0,
            starCost = 0,
            edgeTiltRelief = 0,
            cleanScoreMultiplier = 1.0f,
            repairTimerMs = GameConfig.WEAK_TIMER_MS,
            repairScore = GameConfig.REPAIR_SCORE,
            cleanTiltDecay = 1,
            counterCharges = GameConfig.COUNTERWEIGHT_CHARGES
        ),
        BlueprintSpec(
            id = 2,
            rivetCost = 150,
            starCost = 0,
            edgeTiltRelief = 1,
            cleanScoreMultiplier = 1.0f,
            repairTimerMs = GameConfig.WEAK_TIMER_MS,
            repairScore = GameConfig.REPAIR_SCORE,
            cleanTiltDecay = 1,
            counterCharges = GameConfig.COUNTERWEIGHT_CHARGES
        ),
        BlueprintSpec(
            id = 3,
            rivetCost = 300,
            starCost = 0,
            edgeTiltRelief = 0,
            cleanScoreMultiplier = 1.2f,
            repairTimerMs = GameConfig.WEAK_TIMER_MS,
            repairScore = GameConfig.REPAIR_SCORE,
            cleanTiltDecay = 1,
            counterCharges = GameConfig.COUNTERWEIGHT_CHARGES
        ),
        BlueprintSpec(
            id = 4,
            rivetCost = 500,
            starCost = 0,
            edgeTiltRelief = 0,
            cleanScoreMultiplier = 1.0f,
            repairTimerMs = GameConfig.WEAK_TIMER_LATTICE_MS,
            repairScore = GameConfig.REPAIR_SCORE_LATTICE,
            cleanTiltDecay = 1,
            counterCharges = GameConfig.COUNTERWEIGHT_CHARGES
        ),
        BlueprintSpec(
            id = 5,
            rivetCost = 800,
            starCost = 20,
            edgeTiltRelief = 0,
            cleanScoreMultiplier = 1.0f,
            repairTimerMs = GameConfig.WEAK_TIMER_MS,
            repairScore = GameConfig.REPAIR_SCORE,
            cleanTiltDecay = 2,
            counterCharges = GameConfig.COUNTERWEIGHT_CHARGES_CROWN
        )
    )

    val missionPool: List<MissionSpec> = listOf(
        MissionSpec(1, MissionKind.FLOORS_TOTAL, 40, 40),
        MissionSpec(2, MissionKind.CLEAN_IN_STAGE, 15, 60),
        MissionSpec(3, MissionKind.REPAIRS_TOTAL, 5, 50),
        MissionSpec(4, MissionKind.CLEAR_UNDER_LEAN, 1, 70),
        MissionSpec(5, MissionKind.COUNTERWEIGHTS_TOTAL, 10, 40),
        MissionSpec(6, MissionKind.FAST_RELEASES_TOTAL, 20, 55),
        MissionSpec(7, MissionKind.STAGES_CLEARED, 3, 60),
        MissionSpec(8, MissionKind.STREAK_REACHED, 10, 65)
    )

    val fallbackSchedule: List<SectionPlan> = listOf(
        SectionPlan(2, 1, 0),
        SectionPlan(1, 2, 0),
        SectionPlan(3, 1, 1),
        SectionPlan(0, 2, 1),
        SectionPlan(2, 1, 0),
        SectionPlan(4, 2, -1),
        SectionPlan(3, 1, -1),
        SectionPlan(1, 2, 0),
        SectionPlan(2, 3, 0),
        SectionPlan(0, 1, 1),
        SectionPlan(3, 2, 1),
        SectionPlan(4, 1, 0),
        SectionPlan(2, 2, -1),
        SectionPlan(1, 1, -1),
        SectionPlan(3, 3, 0),
        SectionPlan(0, 2, 0),
        SectionPlan(2, 1, 1),
        SectionPlan(4, 2, 1),
        SectionPlan(1, 1, 0),
        SectionPlan(3, 2, 0)
    )

    fun stage(index: Int): StageDef = stages[index.coerceIn(0, stages.lastIndex)]

    fun blueprint(id: Int): BlueprintSpec =
        blueprints.firstOrNull { it.id == id } ?: blueprints.first()
}
