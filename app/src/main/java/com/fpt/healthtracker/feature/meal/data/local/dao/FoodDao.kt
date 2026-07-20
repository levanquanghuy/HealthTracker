package com.fpt.healthtracker.feature.meal.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.fpt.healthtracker.feature.meal.data.local.entity.FoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("""SELECT * FROM foods WHERE normalizedName LIKE '%' || :normalizedQuery || '%' ORDER BY isBuiltIn ASC, name ASC""")
    fun searchFoods(normalizedQuery: String): Flow<List<FoodEntity>>

    @Query("""SELECT * FROM foods ORDER BY isBuiltIn ASC, name ASC""")
    fun observeAllFoods(): Flow<List<FoodEntity>>

    @Insert
    suspend fun insertFoods(foods: List<FoodEntity>)
    @Insert
    suspend fun insertFood(food: FoodEntity): Long

    @Query("SELECT COUNT (*) FROM foods")
    suspend fun countFood(): Int
}