package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.repositories.models.UserData
import kotlinx.coroutines.flow.Flow

/**
 * Repository responsable de l'inscription, de la connexion et de la session utilisateur active.
 */
interface AuthRepository {
    /** Observe en continu l'utilisateur actuellement connecté. */
    fun observeCurrentUser(): Flow<UserData?>
    /** Retourne l'utilisateur actif de façon ponctuelle. */
    suspend fun getCurrentUser(): UserData?
    /** Crée un nouveau compte utilisateur isolé et ouvre sa session. */
    suspend fun register(
        fullName: String,
        username: String,
        email: String,
        password: String
    ): UserData
    /** Vérifie les identifiants et restaure la session du compte. */
    suspend fun login(
        identifier: String,
        password: String
    ): UserData
    /** Ferme la session utilisateur active sans supprimer ses données. */
    suspend fun logout()
}
