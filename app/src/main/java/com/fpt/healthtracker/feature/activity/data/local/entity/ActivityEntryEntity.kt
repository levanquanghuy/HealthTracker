package com.fpt.healthtracker.feature.activity.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.fpt.healthtracker.feature.activity.domain.model.ActivityType

@Entity(
    tableName = "activity_entries",
    foreignKeys = [
        ForeignKey(
            entity = ActivityTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["activityTypeId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
)
data class ActivityEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val activityTypeId: Int,
    val dateEpochDay: Long,
    val durationMinutes: Int,
    val weightKg: Double,
    val caloriesBurned: Double,
    val createdAtEpochMillis: Long
)