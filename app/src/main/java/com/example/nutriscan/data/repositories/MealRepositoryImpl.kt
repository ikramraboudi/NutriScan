package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.data_sources.local.dao.MealEntryDao
import com.example.nutriscan.data.data_sources.local.dto.toMealEntryData
import com.example.nutriscan.data.data_sources.local.dto.toMealEntryEntity
import com.example.nutriscan.data.repositories.models.MealEntryData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implémentation du repository des repas communiquant avec MealEntryDao (Room).
 * Les données du journal alimentaire sont 100% locales et privées.
 */
class MealRepositoryImpl @Inject constructor(
    private val mealEntryDao: MealEntryDao
) : MealRepository {

    override fun observeEntriesByDate(date: String): Flow<List<MealEntryData>> {
        return mealEntryDao.observeEntriesByDate(date).map { list ->
            list.map { it.toMealEntryData() }
        }
    }

    override fun observeEntriesBetween(startDate: String, endDate: String): Flow<List<MealEntryData>> {
        return mealEntryDao.observeEntriesBetween(startDate, endDate).map { list ->
            list.map { it.toMealEntryData() }
        }
    }

    override fun observeAllEntries(): Flow<List<MealEntryData>> {
        return mealEntryDao.observeAllEntries().map { list ->
            list.map { it.toMealEntryData() }
        }
    }

    override suspend fun addEntry(entry: MealEntryData): Long {
        return mealEntryDao.insertMealEntry(entry.toMealEntryEntity())
    }

    override suspend fun getEntryById(id: Long): MealEntryData? {
        return mealEntryDao.getMealEntryById(id)?.toMealEntryData()
    }

    override suspend fun deleteEntry(id: Long) {
        mealEntryDao.deleteMealEntry(id)
    }

    override suspend fun clearAllEntries() {
        mealEntryDao.clearAllMealEntries()
    }
}
