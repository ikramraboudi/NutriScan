package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.models.toNutritionGoalData
import com.example.nutriscan.domain.models.NutritionGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case de sauvegarde des objectifs nutritionnels et des préférences utilisateur.
 */
class SaveNutritionGoalUseCase @Inject constructor(
    private val goalRepository: GoalRepository
) {

    /** Contrôle le seuil minimum (>= 800 kcal) puis persiste les objectifs dans Room. */
    operator fun invoke(goal: NutritionGoal): Flow<Resource<Unit>> = flow {
        if (goal.dailyCalories < 800) {
            emit(Resource.Error("L'objectif calorique minimum est de 800 kcal"))
            return@flow
        }

        try {
            emit(Resource.Loading())
            goalRepository.saveGoal(goal.toNutritionGoalData())
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Impossible de sauvegarder les objectifs"))
        }
    }
}
