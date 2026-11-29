package com.example.nutriscan.data.data_sources.local.dto

import androidx.room.Entity

/**
 * Entité Room stockant l'hydratation quotidienne (ml d'eau) isolée par utilisateur et par date.
 */
@Entity(tableName = "hydrations", primaryKeys = ["userId", "date"])
data class HydrationEntity(
    val userId: String,
    val date: String,
    val waterMl: Int = 0
)
