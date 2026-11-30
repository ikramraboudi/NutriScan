package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.models.toMealEntry
import com.example.nutriscan.domain.models.MealEntry
import javax.inject.Inject

/**
 * Use case récupérant une entrée de repas par son identifiant pour édition.
 */
class GetMealEntryByIdUseCase @Inject constructor(
    private val mealRepository: MealRepository
) {
    /** Retourne un repas précis par ID pour pré-remplir le formulaire d'édition. */
    suspend operator fun invoke(id: Long): MealEntry? {
        return mealRepository.getEntryById(id)?.toMealEntry()
    }
}
