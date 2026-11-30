package com.example.nutriscan.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nutriscan.data.data_sources.local.dto.HydrationEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO gérant l'hydratation quotidienne par utilisateur et par date.
 */
@Dao
interface HydrationDao {

    /** Observe en temps réel les ml d'eau bus à une date donnée pour l'utilisateur. */
    @Query("SELECT waterMl FROM hydrations WHERE userId = :userId AND date = :date LIMIT 1")
    fun observeWaterMl(userId: String, date: String): Flow<Int?>

    /** Lit l'entrée d'hydratation d'un utilisateur pour une date précise. */
    @Query("SELECT * FROM hydrations WHERE userId = :userId AND date = :date LIMIT 1")
    suspend fun getHydration(userId: String, date: String): HydrationEntity?

    /** Insère ou met à jour l'hydratation quotidienne. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHydration(entity: HydrationEntity)
}
