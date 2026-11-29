package com.example.nutriscan.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nutriscan.data.data_sources.local.dto.MealEntryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) pour les entrées de repas du journal alimentaire.
 */
@Dao
interface MealEntryDao {

    @Query("SELECT * FROM meal_entries WHERE date = :date ORDER BY timestamp ASC")
    fun observeEntriesByDate(date: String): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC, timestamp ASC")
    fun observeEntriesBetween(startDate: String, endDate: String): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries ORDER BY timestamp DESC")
    fun observeAllEntries(): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries WHERE id = :id LIMIT 1")
    suspend fun getMealEntryById(id: Long): MealEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealEntry(entry: MealEntryEntity): Long

    @Query("DELETE FROM meal_entries WHERE id = :id")
    suspend fun deleteMealEntry(id: Long)

    @Query("DELETE FROM meal_entries")
    suspend fun clearAllMealEntries()
}
