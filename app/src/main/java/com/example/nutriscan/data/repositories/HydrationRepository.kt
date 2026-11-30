package com.example.nutriscan.data.repositories

import kotlinx.coroutines.flow.Flow

/**
 * Interface du repository gérant le suivi quotidien d'hydratation (ml d'eau).
 */
interface HydrationRepository {
    /** Observe en temps réel les ml d'eau bus à une date donnée. */
    fun observeWaterMl(date: String): Flow<Int>
    /** Ajoute ou retire un delta en ml à l'hydratation du jour. */
    suspend fun addWaterMl(date: String, deltaMl: Int)
}
