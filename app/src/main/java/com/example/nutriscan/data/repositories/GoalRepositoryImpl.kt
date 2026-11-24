package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dto.toNutritionGoalData
import com.example.nutriscan.data.data_sources.local.dto.toNutritionGoalEntity
import com.example.nutriscan.data.repositories.models.NutritionGoalData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implémentation du repository des objectifs nutritionnels via NutritionGoalDao (Room).
 */
class GoalRepositoryImpl @Inject constructor(
    private val nutritionGoalDao: NutritionGoalDao
) : GoalRepository {

    override fun observeGoal(): Flow<NutritionGoalData?> {
        return nutritionGoalDao.observeGoal().map { it?.toNutritionGoalData() }
    }

    override suspend fun getGoal(): NutritionGoalData? {
        return nutritionGoalDao.getGoal()?.toNutritionGoalData()
    }

    override suspend fun saveGoal(goal: NutritionGoalData) {
        nutritionGoalDao.saveGoal(goal.toNutritionGoalEntity())
    }
}
