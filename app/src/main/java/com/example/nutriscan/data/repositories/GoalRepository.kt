package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.repositories.models.NutritionGoalData
import kotlinx.coroutines.flow.Flow

/**
 * Interface du repository pour les objectifs nutritionnels, allergies et profil de l'utilisateur.
 */
interface GoalRepository {

    /**
     * Observe en temps réel les objectifs et le profil utilisateur.
     */
    fun observeGoal(): Flow<NutritionGoalData?>

    /**
     * Récupère l'instantané des objectifs actuels.
     */
    suspend fun getGoal(): NutritionGoalData?

    /**
     * Sauvegarde ou met à jour les objectifs et le profil.
     */
    suspend fun saveGoal(goal: NutritionGoalData)
}
