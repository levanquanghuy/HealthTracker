package com.fpt.healthtracker.feature.activity.presentation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.fpt.healthtracker.R
import com.fpt.healthtracker.feature.activity.domain.model.ActivityType

@Composable
fun ActivityType.localizedName(): String {
    val resourceId = activityNameResource(name)
    return if (resourceId == null) {
        name
    } else {
        stringResource(resourceId)
    }
}

@StringRes
private fun activityNameResource(name: String): Int? {
    return when (name) {
        "Đi bộ" -> R.string.activity_walking
        "Chạy bộ" -> R.string.activity_running
        "Đạp xe" -> R.string.activity_cycling
        "Bơi lội" -> R.string.activity_swimming
        "Yoga" -> R.string.activity_yoga
        "Gym - tập tạ" -> R.string.activity_weight_training
        "Leo cầu thang" -> R.string.activity_stair_climbing
        "Nhảy dây" -> R.string.activity_jump_rope
        "Cầu lông" -> R.string.activity_badminton
        "Bóng đá" -> R.string.activity_football
        "Bóng rổ" -> R.string.activity_basketball
        "Aerobic" -> R.string.activity_aerobics
        "Khiêu vũ" -> R.string.activity_dancing
        "Đi bộ đường dài" -> R.string.activity_hiking
        "Bóng bàn" -> R.string.activity_table_tennis
        else -> null
    }
}
