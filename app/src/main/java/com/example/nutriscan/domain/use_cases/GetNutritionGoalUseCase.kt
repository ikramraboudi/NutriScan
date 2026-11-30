package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.models.toNutritionGoal
import com.example.nutriscan.domain.models.NutritionGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case d'observation des objectifs nutritionnels et du profil utilisateur.
 */
class GetNutritionGoalUseCase @Inject constructor(
    private val goalRepository: GoalRepository
) {

    /** Observe les objectifs nutritionnels (avec valeurs par défaut si absents). */
    operator fun invoke(): Flow<Resource<NutritionGoal>> = flow {
        emit(Resource.Loading())
        try {
            goalRepository.observeGoal().collect { goalData ->
                val goal = goalData?.toNutritionGoal() ?: NutritionGoal()
                emit(Resource.Success(goal))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Impossible de charger les objectifs"))
        }
    }
}
