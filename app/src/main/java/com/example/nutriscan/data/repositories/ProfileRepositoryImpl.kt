package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dto.NutritionGoalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implémentation de ProfileRepository adossée à NutritionGoalDao (Room).
 */
class ProfileRepositoryImpl @Inject constructor(
    private val nutritionGoalDao: NutritionGoalDao
) : ProfileRepository {

    override fun observeLanguageCode(): Flow<String> {
        return nutritionGoalDao.observeLanguageCode().map { code ->
            normalizeLanguageCode(code)
        }
    }

    override suspend fun saveLanguageCode(languageCode: String) {
        val safeCode = normalizeLanguageCode(languageCode)
        val current = nutritionGoalDao.getGoal() ?: NutritionGoalEntity()
        nutritionGoalDao.saveGoal(current.copy(languageCode = safeCode))
    }

    companion object {
        private val SUPPORTED_LANGUAGES = setOf("fr", "ar", "en")

        fun normalizeLanguageCode(code: String?): String {
            val cleaned = code?.trim()?.lowercase() ?: "fr"
            return if (cleaned in SUPPORTED_LANGUAGES) cleaned else "fr"
        }
    }
}
