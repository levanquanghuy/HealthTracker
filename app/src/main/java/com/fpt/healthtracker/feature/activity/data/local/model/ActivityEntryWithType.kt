package com.fpt.healthtracker.feature.activity.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.fpt.healthtracker.feature.activity.data.local.entity.ActivityEntryEntity
import com.fpt.healthtracker.feature.activity.data.local.entity.ActivityTypeEntity

data class ActivityEntryWithType(
    @Embedded
    val entry: ActivityEntryEntity,
    @Relation(
        parentColumn = "activityTypeId",
        entityColumn = "id"
    )
    val activityType: ActivityTypeEntity
)