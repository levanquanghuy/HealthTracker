package com.fpt.healthtracker.feature.activity.domain.usecase

import com.fpt.healthtracker.feature.activity.domain.calculator.ActivityCalorieCalculator
import com.fpt.healthtracker.feature.activity.domain.model.ActivityEntry
import com.fpt.healthtracker.feature.activity.domain.model.ActivityType
import com.fpt.healthtracker.feature.activity.domain.repository.ActivityRepository
import com.fpt.healthtracker.feature.profile.domain.usecase.GetUserProfileUseCase
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

class AddActivityEntryUseCase @Inject constructor(
    private val repository: ActivityRepository,
    private val getUserProfile: GetUserProfileUseCase,
    private val calorieCalculator: ActivityCalorieCalculator
) {
    suspend operator fun invoke(
        activityType: ActivityType,
        date: LocalDate,
        durationMinutes: Int
    ) {
        require(activityType.id > 0) {
            "Loại hoạt động không hợp lệ"
        }

        require(durationMinutes > 0) {
            "Thời gian phải lớn hơn 0"
        }

        val profile = getUserProfile().first()

        val caloriesBurned = calorieCalculator.calculate(
            met = activityType.met,
            weightKg = profile.weightKg,
            durationMinutes = durationMinutes
        )

        val entry = ActivityEntry(
            activityType = activityType,
            date = date,
            durationMinutes = durationMinutes,
            weightKg = profile.weightKg,
            caloriesBurned = caloriesBurned
        )

        repository.addEntry(entry)
    }
}