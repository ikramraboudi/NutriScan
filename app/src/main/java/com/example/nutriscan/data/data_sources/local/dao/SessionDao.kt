package com.example.nutriscan.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nutriscan.data.data_sources.local.dto.SessionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO gérant la session utilisateur active dans Room.
 */
@Dao
interface SessionDao {

    @Query("SELECT activeUserId FROM sessions WHERE id = 1 LIMIT 1")
    fun observeActiveUserId(): Flow<String?>

    @Query("SELECT activeUserId FROM sessions WHERE id = 1 LIMIT 1")
    suspend fun getActiveUserId(): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: SessionEntity)

    @Query("UPDATE sessions SET activeUserId = NULL, updatedAt = :timestamp WHERE id = 1")
    suspend fun clearSession(timestamp: Long = System.currentTimeMillis())
}
