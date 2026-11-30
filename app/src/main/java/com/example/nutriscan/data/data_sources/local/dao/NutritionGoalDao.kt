package com.example.nutriscan.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nutriscan.data.data_sources.local.dto.NutritionGoalEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) pour les objectifs nutritionnels et le profil utilisateur.
 */
@Dao
interface NutritionGoalDao {

    /** Observe en continu les objectifs nutritionnels de l'utilisateur. */
    @Query("SELECT * FROM nutrition_goals WHERE userId = :userId LIMIT 1")
    fun observeGoal(userId: String): Flow<NutritionGoalEntity?>

    /** Lit de façon ponctuelle les objectifs de l'utilisateur. */
    @Query("SELECT * FROM nutrition_goals WHERE userId = :userId LIMIT 1")
    suspend fun getGoal(userId: String): NutritionGoalEntity?

    /** Observe le code langue ("fr", "ar", "en") enregistré pour l'utilisateur. */
    @Query("SELECT languageCode FROM nutrition_goals WHERE userId = :userId LIMIT 1")
    fun observeLanguageCode(userId: String): Flow<String?>

    /** Enregistre ou met à jour le profil et les objectifs dans Room. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGoal(goal: NutritionGoalEntity)
}
