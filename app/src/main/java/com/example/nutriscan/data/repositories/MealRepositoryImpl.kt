package com.example.nutriscan.data.repositories

import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.data_sources.local.dao.MealEntryDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dto.toMealEntryData
import com.example.nutriscan.data.data_sources.local.dto.toMealEntryEntity
import com.example.nutriscan.data.repositories.models.MealEntryData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implémentation du repository des repas communiquant avec MealEntryDao (Room).
 * Les données du journal alimentaire sont 100% locales, privées et isolées par utilisateur.
 */
class MealRepositoryImpl @Inject constructor(
    private val mealEntryDao: MealEntryDao,
    private val sessionDao: SessionDao
) : MealRepository {

    private suspend fun activeUserId(): String =
        sessionDao.getActiveUserId() ?: Constants.GUEST_USER_ID

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeEntriesByDate(date: String): Flow<List<MealEntryData>> {
        return sessionDao.observeActiveUserId().flatMapLatest { activeId ->
            val userId = activeId ?: Constants.GUEST_USER_ID
            mealEntryDao.observeEntriesByDate(userId, date).map { list ->
                list.map { it.toMealEntryData() }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeEntriesBetween(startDate: String, endDate: String): Flow<List<MealEntryData>> {
        return sessionDao.observeActiveUserId().flatMapLatest { activeId ->
            val userId = activeId ?: Constants.GUEST_USER_ID
            mealEntryDao.observeEntriesBetween(userId, startDate, endDate).map { list ->
                list.map { it.toMealEntryData() }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeAllEntries(): Flow<List<MealEntryData>> {
        return sessionDao.observeActiveUserId().flatMapLatest { activeId ->
            val userId = activeId ?: Constants.GUEST_USER_ID
            mealEntryDao.observeAllEntries(userId).map { list ->
                list.map { it.toMealEntryData() }
            }
        }
    }

    override suspend fun addEntry(entry: MealEntryData): Long {
        val userId = activeUserId()
        return mealEntryDao.insertMealEntry(entry.copy(userId = userId).toMealEntryEntity())
    }

    override suspend fun getEntryById(id: Long): MealEntryData? {
        return mealEntryDao.getMealEntryById(activeUserId(), id)?.toMealEntryData()
    }

    override suspend fun deleteEntry(id: Long) {
        mealEntryDao.deleteMealEntry(activeUserId(), id)
    }

    override suspend fun clearAllEntries() {
        mealEntryDao.clearAllMealEntries(activeUserId())
    }
}
