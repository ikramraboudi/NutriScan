package com.example.nutriscan.data.repositories

import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dto.toNutritionGoalData
import com.example.nutriscan.data.data_sources.local.dto.toNutritionGoalEntity
import com.example.nutriscan.data.repositories.models.NutritionGoalData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implémentation du repository des objectifs nutritionnels via NutritionGoalDao (Room),
 * isolée par utilisateur actif.
 */
class GoalRepositoryImpl @Inject constructor(
    private val nutritionGoalDao: NutritionGoalDao,
    private val sessionDao: SessionDao
) : GoalRepository {

    /** Observe en temps réel les objectifs du compte connecté. */
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeGoal(): Flow<NutritionGoalData?> {
        return sessionDao.observeActiveUserId().flatMapLatest { activeUserId ->
            val userId = activeUserId ?: Constants.GUEST_USER_ID
            nutritionGoalDao.observeGoal(userId).map { it?.toNutritionGoalData() }
        }
    }

    /** Lit de façon ponctuelle les objectifs de l'utilisateur actif. */
    override suspend fun getGoal(): NutritionGoalData? {
        val userId = sessionDao.getActiveUserId() ?: Constants.GUEST_USER_ID
        return nutritionGoalDao.getGoal(userId)?.toNutritionGoalData()
    }

    /** Sauvegarde les objectifs dans Room pour l'utilisateur actif. */
    override suspend fun saveGoal(goal: NutritionGoalData) {
        val userId = sessionDao.getActiveUserId() ?: Constants.GUEST_USER_ID
        nutritionGoalDao.saveGoal(goal.copy(userId = userId).toNutritionGoalEntity())
    }
}
