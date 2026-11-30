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

    /** Observe les repas d'un utilisateur pour une date donnée (ordre chronologique). */
    @Query("SELECT * FROM meal_entries WHERE userId = :userId AND date = :date ORDER BY timestamp ASC")
    fun observeEntriesByDate(userId: String, date: String): Flow<List<MealEntryEntity>>

    /** Observe les repas compris entre deux dates incluses pour les stats et PDF. */
    @Query("SELECT * FROM meal_entries WHERE userId = :userId AND date BETWEEN :startDate AND :endDate ORDER BY date ASC, timestamp ASC")
    fun observeEntriesBetween(userId: String, startDate: String, endDate: String): Flow<List<MealEntryEntity>>

    /** Observe l'historique complet des repas de l'utilisateur (plus récents d'abord). */
    @Query("SELECT * FROM meal_entries WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeAllEntries(userId: String): Flow<List<MealEntryEntity>>

    /** Récupère un repas précis par son identifiant pour modification. */
    @Query("SELECT * FROM meal_entries WHERE userId = :userId AND id = :id LIMIT 1")
    suspend fun getMealEntryById(userId: String, id: Long): MealEntryEntity?

    /** Insère ou remplace un repas et retourne son ID généré. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealEntry(entry: MealEntryEntity): Long

    /** Supprime un repas précis appartenant à l'utilisateur. */
    @Query("DELETE FROM meal_entries WHERE userId = :userId AND id = :id")
    suspend fun deleteMealEntry(userId: String, id: Long)

    /** Efface tous les repas enregistrés de l'utilisateur. */
    @Query("DELETE FROM meal_entries WHERE userId = :userId")
    suspend fun clearAllMealEntries(userId: String)
}
