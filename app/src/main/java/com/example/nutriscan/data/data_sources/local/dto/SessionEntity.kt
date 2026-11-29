package com.example.nutriscan.data.data_sources.local.dto

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entité Room persistant l'identifiant de l'utilisateur actuellement connecté entre les redémarrages.
 */
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey
    val id: Int = 1,
    val activeUserId: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
