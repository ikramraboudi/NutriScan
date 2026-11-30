package com.example.nutriscan.data.data_sources.local.dto

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.nutriscan.data.repositories.models.UserData

/**
 * Entité Room stockant un compte utilisateur local avec mot de passe haché en SHA-256.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val userId: String,
    val fullName: String,
    val username: String,
    val email: String = "",
    val passwordHash: String,
    val createdAt: Long = System.currentTimeMillis(),
    val avatarUri: String? = null
)

/** Convertit l'entité compte UserEntity vers le modèle UserData (sans hash). */
fun UserEntity.toUserData(): UserData {
    return UserData(
        userId = userId,
        fullName = fullName,
        username = username,
        email = email,
        createdAt = createdAt,
        avatarUri = avatarUri
    )
}
