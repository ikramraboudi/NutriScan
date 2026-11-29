package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.repositories.models.UserData
import kotlinx.coroutines.flow.Flow

/**
 * Repository responsable de l'inscription, de la connexion et de la session utilisateur active.
 */
interface AuthRepository {
    fun observeCurrentUser(): Flow<UserData?>
    suspend fun getCurrentUser(): UserData?
    suspend fun register(
        fullName: String,
        username: String,
        email: String,
        password: String
    ): UserData
    suspend fun login(
        identifier: String,
        password: String
    ): UserData
    suspend fun logout()
}
