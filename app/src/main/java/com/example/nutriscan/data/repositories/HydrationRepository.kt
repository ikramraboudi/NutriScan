package com.example.nutriscan.data.repositories

import kotlinx.coroutines.flow.Flow

/**
 * Interface du repository gérant le suivi quotidien d'hydratation (ml d'eau).
 */
interface HydrationRepository {
    fun observeWaterMl(date: String): Flow<Int>
    suspend fun addWaterMl(date: String, deltaMl: Int)
}
