package com.example.nutriscan.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nutriscan.data.data_sources.local.dto.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO de gestion des comptes utilisateurs locaux dans Room.
 */
@Dao
interface UserDao {

    /** Insère un nouveau compte utilisateur local dans Room. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    /** Recherche un compte par pseudo ou email (insensible à la casse). */
    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:identifier) OR (email != '' AND LOWER(email) = LOWER(:identifier)) LIMIT 1")
    suspend fun findByLoginIdentifier(identifier: String): UserEntity?

    /** Retourne tous les comptes correspondant au pseudo, email ou nom complet. */
    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:identifier) OR (email != '' AND LOWER(email) = LOWER(:identifier)) OR LOWER(fullName) = LOWER(:identifier)")
    suspend fun findAllMatchingIdentifierOrName(identifier: String): List<UserEntity>

    /** Récupère un utilisateur par son identifiant unique. */
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    /** Observe en temps réel les données du compte connecté. */
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun observeUserById(userId: String): Flow<UserEntity?>

    /** Met à jour le chemin local de la photo de profil de l'utilisateur. */
    @Query("UPDATE users SET avatarUri = :avatarUri WHERE userId = :userId")
    suspend fun updateAvatarUri(userId: String, avatarUri: String?)
}
