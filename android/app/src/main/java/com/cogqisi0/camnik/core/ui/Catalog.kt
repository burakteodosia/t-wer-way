package com.cogqisi0.camnik.core.ui

import com.cogqisi0.camnik.R

fun blueprintDrawable(id: Int): Int = when (id) {
    2 -> R.drawable.sprite_2
    3 -> R.drawable.sprite_3
    4 -> R.drawable.sprite_4
    5 -> R.drawable.sprite_5
    else -> R.drawable.sprite_1
}

fun blueprintNameRes(id: Int): Int = when (id) {
    2 -> R.string.blueprint_2_name
    3 -> R.string.blueprint_3_name
    4 -> R.string.blueprint_4_name
    5 -> R.string.blueprint_5_name
    else -> R.string.blueprint_1_name
}

fun blueprintPassiveRes(id: Int): Int = when (id) {
    2 -> R.string.blueprint_2_passive
    3 -> R.string.blueprint_3_passive
    4 -> R.string.blueprint_4_passive
    5 -> R.string.blueprint_5_passive
    else -> R.string.blueprint_1_passive
}

fun missionTitleRes(id: Int): Int = when (id) {
    2 -> R.string.mission_2
    3 -> R.string.mission_3
    4 -> R.string.mission_4
    5 -> R.string.mission_5
    6 -> R.string.mission_6
    7 -> R.string.mission_7
    8 -> R.string.mission_8
    else -> R.string.mission_1
}

fun formatScore(value: Int): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    val builder = StringBuilder()
    var count = 0
    for (index in digits.lastIndex downTo 0) {
        builder.append(digits[index])
        count += 1
        if (count % 3 == 0 && index > 0) builder.append(',')
    }
    return builder.reverse().toString()
}
