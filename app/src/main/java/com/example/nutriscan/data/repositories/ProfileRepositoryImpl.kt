package com.example.nutriscan.data.repositories

import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dto.NutritionGoalEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implémentation de ProfileRepository adossée à NutritionGoalDao (Room),
 * isolée par utilisateur actif.
 */
class ProfileRepositoryImpl @Inject constructor(
    private val nutritionGoalDao: NutritionGoalDao,
    private val sessionDao: SessionDao
) : ProfileRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeLanguageCode(): Flow<String> {
        return sessionDao.observeActiveUserId().flatMapLatest { activeUserId ->
            val userId = activeUserId ?: Constants.GUEST_USER_ID
            nutritionGoalDao.observeLanguageCode(userId).map { code ->
                normalizeLanguageCode(code)
            }
        }
    }

    override suspend fun saveLanguageCode(languageCode: String) {
        val safeCode = normalizeLanguageCode(languageCode)
        val userId = sessionDao.getActiveUserId() ?: Constants.GUEST_USER_ID
        val current = nutritionGoalDao.getGoal(userId) ?: NutritionGoalEntity(userId = userId)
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
