package com.example.nutriscan.data.repositories

import android.app.Application
import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implémentation locale de HydrationRepository stockant l'eau consommée par date (ml) dans SharedPreferences.
 */
class HydrationRepositoryImpl @Inject constructor(
    application: Application
) : HydrationRepository {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val updateTick = MutableStateFlow(0L)

    override fun observeWaterMl(date: String): Flow<Int> {
        return updateTick.map {
            prefs.getInt(keyForDate(date), 0).coerceAtLeast(0)
        }
    }

    override suspend fun addWaterMl(date: String, deltaMl: Int) {
        val current = prefs.getInt(keyForDate(date), 0)
        val updated = (current + deltaMl).coerceIn(0, 10000)
        prefs.edit().putInt(keyForDate(date), updated).apply()
        updateTick.value = updateTick.value + 1L
    }

    private fun keyForDate(date: String) = "water_ml_$date"

    companion object {
        private const val PREFS_NAME = "nutriscan_hydration_prefs"
    }
}
