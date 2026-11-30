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

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:identifier) OR (email != '' AND LOWER(email) = LOWER(:identifier)) LIMIT 1")
    suspend fun findByLoginIdentifier(identifier: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:identifier) OR (email != '' AND LOWER(email) = LOWER(:identifier)) OR LOWER(fullName) = LOWER(:identifier)")
    suspend fun findAllMatchingIdentifierOrName(identifier: String): List<UserEntity>

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun observeUserById(userId: String): Flow<UserEntity?>

    @Query("UPDATE users SET avatarUri = :avatarUri WHERE userId = :userId")
    suspend fun updateAvatarUri(userId: String, avatarUri: String?)
}
