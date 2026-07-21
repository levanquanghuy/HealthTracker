package com.fpt.healthtracker.core.database.seed

import com.fpt.healthtracker.core.util.normalizeFoodName
import com.fpt.healthtracker.feature.activity.data.local.dao.ActivityDao
import com.fpt.healthtracker.feature.activity.data.local.entity.ActivityTypeEntity
import com.fpt.healthtracker.feature.meal.data.local.dao.FoodDao
import com.fpt.healthtracker.feature.meal.data.local.entity.FoodEntity
import javax.inject.Inject

class DatabaseSeeder @Inject constructor(
    private val foodDao: FoodDao,
    private val activityDao: ActivityDao
) {
    suspend fun seed() {
        seedFoods()
        seedActivityTypes()
    }

    private suspend fun seedFoods() {
        if (foodDao.countFood() > 0) return
        foodDao.insertFoods(defaultFoods)
    }

    private suspend fun seedActivityTypes() {
        if (activityDao.countActivityTypes() > 0) return
        activityDao.insertActivityTypes(defaultActivityTypes)
    }

    private val defaultFoods: List<FoodEntity>
        get() = listOf(
            createFood("Cơm trắng", 100.0, "g", 130.0),
            createFood("Cơm gạo lứt", 100.0, "g", 123.0),
            createFood("Xôi trắng", 100.0, "g", 169.0),
            createFood("Bún tươi", 100.0, "g", 109.0),
            createFood("Phở bò tô nhỏ", 1.0, "tô", 350.0),
            createFood("Phở gà tô nhỏ", 1.0, "tô", 330.0),
            createFood("Bánh mì", 100.0, "g", 265.0),
            createFood("Trứng gà luộc", 1.0, "quả", 78.0),
            createFood("Trứng gà chiên", 1.0, "quả", 90.0),
            createFood("Ức gà chín", 100.0, "g", 165.0),
            createFood("Thịt heo nạc", 100.0, "g", 242.0),
            createFood("Thịt bò", 100.0, "g", 250.0),
            createFood("Cá hồi", 100.0, "g", 208.0),
            createFood("Tôm", 100.0, "g", 99.0),
            createFood("Đậu phụ", 100.0, "g", 76.0),
            createFood("Sữa tươi không đường", 100.0, "ml", 42.0),
            createFood("Sữa chua không đường", 100.0, "g", 63.0),
            createFood("Chuối", 1.0, "quả", 105.0),
            createFood("Táo", 1.0, "quả", 95.0),
            createFood("Cam", 1.0, "quả", 62.0),
            createFood("Dưa hấu", 100.0, "g", 30.0),
            createFood("Bơ", 100.0, "g", 160.0),
            createFood("Bông cải xanh", 100.0, "g", 35.0),
            createFood("Rau chân vịt", 100.0, "g", 23.0),
            createFood("Cà rốt", 100.0, "g", 41.0),
            createFood("Khoai lang luộc", 100.0, "g", 76.0),
            createFood("Khoai tây luộc", 100.0, "g", 87.0),
            createFood("Yến mạch khô", 100.0, "g", 389.0),
            createFood("Đậu phộng", 100.0, "g", 567.0),
            createFood("Hạnh nhân", 100.0, "g", 579.0)
        )

    private fun createFood(
        name: String,
        servingSize: Double,
        servingUnit: String,
        calories: Double
    ): FoodEntity {
        return FoodEntity(
            name = name,
            normalizedName = normalizeFoodName(name),
            servingSize = servingSize,
            servingUnit = servingUnit,
            caloriesPerServing = calories,
            isBuiltIn = true
        )
    }

    private val defaultActivityTypes: List<ActivityTypeEntity>
        get() = listOf(
            createActivityType("Đi bộ", 3.5),
            createActivityType("Chạy bộ", 9.8),
            createActivityType("Đạp xe", 7.5),
            createActivityType("Bơi lội", 8.0),
            createActivityType("Yoga", 2.5),
            createActivityType("Gym - tập tạ", 6.0),
            createActivityType("Leo cầu thang", 8.8),
            createActivityType("Nhảy dây", 12.3),
            createActivityType("Cầu lông", 5.5),
            createActivityType("Bóng đá", 7.0),
            createActivityType("Bóng rổ", 6.5),
            createActivityType("Aerobic", 7.3),
            createActivityType("Khiêu vũ", 4.8),
            createActivityType("Đi bộ đường dài", 6.0),
            createActivityType("Bóng bàn", 4.0)
        )

    private fun createActivityType(
        name: String,
        met: Double
    ): ActivityTypeEntity {
        return ActivityTypeEntity(
            name = name,
            met = met
        )
    }
}