package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.data.repositories.HydrationRepository
import javax.inject.Inject

/**
 * Use case ajustant la quantité d'eau consommée pour une date donnée.
 */
class UpdateWaterIntakeUseCase @Inject constructor(
    private val repository: HydrationRepository
) {
    /** Met à jour la consommation d'eau du jour dans Room. */
    suspend operator fun invoke(date: String, deltaMl: Int) {
        repository.addWaterMl(date, deltaMl)
    }
}
