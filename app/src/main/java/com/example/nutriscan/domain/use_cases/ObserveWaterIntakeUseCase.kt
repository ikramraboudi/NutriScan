package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.data.repositories.HydrationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case observant la quantité d'eau consommée (en ml) pour une date donnée.
 */
class ObserveWaterIntakeUseCase @Inject constructor(
    private val repository: HydrationRepository
) {
    /** Retourne le flux réactif d'eau consommée (ml) pour la date donnée. */
    operator fun invoke(date: String): Flow<Int> = repository.observeWaterMl(date)
}
