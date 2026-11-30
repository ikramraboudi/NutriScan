package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.MealRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case de suppression d'une entrée de repas dans le journal.
 */
class DeleteMealEntryUseCase @Inject constructor(
    private val mealRepository: MealRepository
) {

    /** Supprime une entrée de repas du journal par son identifiant. */
    operator fun invoke(id: Long): Flow<Resource<Unit>> = flow {
        try {
            emit(Resource.Loading())
            mealRepository.deleteEntry(id)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Impossible de supprimer ce repas"))
        }
    }
}
