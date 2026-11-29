package com.example.nutriscan.data.repositories.models

import com.example.nutriscan.domain.models.User

/**
 * Modèle intermédiaire de repository pour les données de compte utilisateur.
 */
data class UserData(
    val userId: String,
    val fullName: String,
    val username: String,
    val email: String,
    val createdAt: Long
)

fun UserData.toUser(): User {
    return User(
        userId = userId,
        fullName = fullName,
        username = username,
        email = email,
        createdAt = createdAt
    )
}
