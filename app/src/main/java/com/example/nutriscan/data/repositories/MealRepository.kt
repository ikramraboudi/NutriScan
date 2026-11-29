package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.repositories.models.MealEntryData
import kotlinx.coroutines.flow.Flow

/**
 * Interface du repository pour la gestion des repas et du journal alimentaire.
 */
interface MealRepository {

    /**
     * Observe en temps réel les repas consommés à une date donnée (format YYYY-MM-DD).
     */
    fun observeEntriesByDate(date: String): Flow<List<MealEntryData>>

    /**
     * Observe les repas consommés sur une période donnée (historique et statistiques).
     */
    fun observeEntriesBetween(startDate: String, endDate: String): Flow<List<MealEntryData>>

    /**
     * Observe l'ensemble des repas enregistrés.
     */
    fun observeAllEntries(): Flow<List<MealEntryData>>

    /**
     * Enregistre un aliment ou plat consommé dans le journal.
     */
    suspend fun addEntry(entry: MealEntryData): Long

    /**
     * Récupère une entrée de repas par son identifiant.
     */
    suspend fun getEntryById(id: Long): MealEntryData?

    /**
     * Supprime une entrée de repas spécifique par son identifiant.
     */
    suspend fun deleteEntry(id: Long)

    /**
     * Vide intégralement les repas enregistrés.
     */
    suspend fun clearAllEntries()
}
