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

    @Query("SELECT waterMl FROM hydrations WHERE userId = :userId AND date = :date LIMIT 1")
    fun observeWaterMl(userId: String, date: String): Flow<Int?>

    @Query("SELECT * FROM hydrations WHERE userId = :userId AND date = :date LIMIT 1")
    suspend fun getHydration(userId: String, date: String): HydrationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHydration(entity: HydrationEntity)
}
