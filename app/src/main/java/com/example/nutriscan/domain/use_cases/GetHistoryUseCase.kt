package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.models.toMealEntry
import com.example.nutriscan.domain.models.MealEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case d'observation de l'historique complet des repas enregistrés.
 */
class GetHistoryUseCase @Inject constructor(
    private val mealRepository: MealRepository
) {

    /** Observe toute la chronologie des repas enregistrés par l'utilisateur. */
    operator fun invoke(): Flow<Resource<List<MealEntry>>> = flow {
        emit(Resource.Loading())
        try {
            mealRepository.observeAllEntries().collect { entities ->
                val domainEntries = entities.map { it.toMealEntry() }
                emit(Resource.Success(domainEntries))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur lors du chargement de l'historique des repas"))
        }
    }
}
