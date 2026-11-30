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

    /** Observe en temps réel l'identifiant du compte connecté (ou null). */
    @Query("SELECT activeUserId FROM sessions WHERE id = 1 LIMIT 1")
    fun observeActiveUserId(): Flow<String?>

    /** Lit l'identifiant de session actif en ponctuel. */
    @Query("SELECT activeUserId FROM sessions WHERE id = 1 LIMIT 1")
    suspend fun getActiveUserId(): String?

    /** Enregistre l'identifiant de l'utilisateur connecté dans Room. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: SessionEntity)

    /** Ferme la session active sans supprimer les données du compte. */
    @Query("UPDATE sessions SET activeUserId = NULL, updatedAt = :timestamp WHERE id = 1")
    suspend fun clearSession(timestamp: Long = System.currentTimeMillis())
}
