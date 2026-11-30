package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.models.toMealEntryData
import com.example.nutriscan.domain.models.MealEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case d'ajout d'un aliment au journal d'un repas.
 */
class AddMealEntryUseCase @Inject constructor(
    private val mealRepository: MealRepository
) {

    /** Valide nom et grammage puis enregistre le repas via MealRepository. */
    operator fun invoke(entry: MealEntry): Flow<Resource<Long>> = flow {
        if (entry.foodName.isBlank()) {
            emit(Resource.Error("Le nom de l'aliment ne peut pas être vide"))
            return@flow
        }
        if (entry.grams <= 0) {
            emit(Resource.Error("La portion en grammes doit être supérieure à 0"))
            return@flow
        }

        try {
            emit(Resource.Loading())
            val id = mealRepository.addEntry(entry.toMealEntryData())
            emit(Resource.Success(id))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Impossible d'enregistrer le repas"))
        }
    }
}
