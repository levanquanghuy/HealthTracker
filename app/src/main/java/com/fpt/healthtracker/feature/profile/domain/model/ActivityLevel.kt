package com.fpt.healthtracker.feature.profile.domain.model

enum class ActivityLevel(
    val tdeeMultiplier: Double
) {
    SEDENTARY(1.2),
    LIGHTLY_ACTIVE(1.375),
    MODERATELY_ACTIVE(1.55),
    VERY_ACTIVE(1.725),
    EXTRA_ACTIVE(1.9)
}