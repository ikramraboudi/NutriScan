package com.example.nutriscan.domain.models

/**
 * Modèle métier pur représentant un compte utilisateur authentifié.
 */
data class User(
    val userId: String,
    val fullName: String,
    val username: String,
    val email: String = "",
    val createdAt: Long = 0L,
    val avatarUri: String? = null
)
