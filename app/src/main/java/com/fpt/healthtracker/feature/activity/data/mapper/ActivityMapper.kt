package com.fpt.healthtracker.feature.activity.data.mapper

import com.fpt.healthtracker.feature.activity.data.local.entity.ActivityEntryEntity
import com.fpt.healthtracker.feature.activity.data.local.entity.ActivityTypeEntity
import com.fpt.healthtracker.feature.activity.data.local.model.ActivityEntryWithType
import com.fpt.healthtracker.feature.activity.domain.model.ActivityEntry
import com.fpt.healthtracker.feature.activity.domain.model.ActivityType
import java.time.LocalDate

fun ActivityTypeEntity.toDomain(): ActivityType {
    return ActivityType(
        id = id,
        name = name,
        met = met
    )
}

fun ActivityEntryWithType.toDomain(): ActivityEntry {
    return ActivityEntry(
        id = entry.id,
        activityType = activityType.toDomain(),
        date = LocalDate.ofEpochDay(entry.dateEpochDay),
        durationMinutes = entry.durationMinutes,
        weightKg = entry.weightKg,
        caloriesBurned = entry.caloriesBurned
    )
}

fun ActivityEntry.toEntity(): ActivityEntryEntity {
    return ActivityEntryEntity(
        id = id,
        activityTypeId = activityType.id,
        dateEpochDay = date.toEpochDay(),
        durationMinutes = durationMinutes,
        weightKg = weightKg,
        caloriesBurned = caloriesBurned,
        createdAtEpochMillis = System.currentTimeMillis()
    )
}