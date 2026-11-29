package com.example.nutriscan.data.repositories

import kotlinx.coroutines.flow.Flow

/**
 * Interface du repository gérant les préférences du profil utilisateur (langue d'affichage).
 */
interface ProfileRepository {

    /**
     * Observe en temps réel le code langue sélectionné ("fr", "ar", "en").
     */
    fun observeLanguageCode(): Flow<String>

    /**
     * Sauvegarde la langue sélectionnée dans la base locale Room.
     */
    suspend fun saveLanguageCode(languageCode: String)
}
