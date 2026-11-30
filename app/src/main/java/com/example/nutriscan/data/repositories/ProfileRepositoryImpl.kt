package com.example.nutriscan.data.repositories

import android.app.Application
import android.net.Uri
import com.example.nutriscan.common.Constants
import com.example.nutriscan.common.compressMealImageUri
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dao.UserDao
import com.example.nutriscan.data.data_sources.local.dto.NutritionGoalEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.io.File
import java.net.URI
import javax.inject.Inject

/**
 * Implémentation de ProfileRepository adossée à NutritionGoalDao & UserDao (Room),
 * isolée par utilisateur actif.
 */
class ProfileRepositoryImpl @Inject constructor(
    private val nutritionGoalDao: NutritionGoalDao,
    private val userDao: UserDao,
    private val sessionDao: SessionDao,
    private val application: Application
) : ProfileRepository {

    /** Observe en temps réel le code langue actif ("fr", "ar", "en"). */
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeLanguageCode(): Flow<String> {
        return sessionDao.observeActiveUserId().flatMapLatest { activeUserId ->
            val userId = activeUserId ?: Constants.GUEST_USER_ID
            nutritionGoalDao.observeLanguageCode(userId).map { code ->
                normalizeLanguageCode(code)
            }
        }
    }

    /** Persiste la langue choisie dans Room pour l'utilisateur actif. */
    override suspend fun saveLanguageCode(languageCode: String) {
        val safeCode = normalizeLanguageCode(languageCode)
        val userId = sessionDao.getActiveUserId() ?: Constants.GUEST_USER_ID
        val current = nutritionGoalDao.getGoal(userId) ?: NutritionGoalEntity(userId = userId)
        nutritionGoalDao.saveGoal(current.copy(languageCode = safeCode))
    }

    /** Observe l'URI locale de la photo de profil du compte connecté. */
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeAvatarUri(): Flow<String?> {
        return sessionDao.observeActiveUserId().flatMapLatest { activeUserId ->
            if (activeUserId.isNullOrBlank()) {
                flowOf(null)
            } else {
                userDao.observeUserById(activeUserId).map { it?.avatarUri }
            }
        }
    }

    /** Compresse et copie la photo dans filesDir/avatars (ou la supprime si null). */
    override suspend fun updateProfilePhoto(sourceUriString: String?): String? {
        val userId = sessionDao.getActiveUserId() ?: return null
        val avatarsDir = File(application.filesDir, AVATARS_DIR).apply { mkdirs() }
        val destFile = File(avatarsDir, "user_$userId.jpg")

        if (sourceUriString.isNullOrBlank()) {
            if (destFile.exists()) {
                destFile.delete()
            }
            userDao.updateAvatarUri(userId, null)
            return null
        }

        val bytes = if (sourceUriString.startsWith("file:", ignoreCase = true)) {
            File(URI(sourceUriString)).readBytes()
        } else {
            val parsedUri = Uri.parse(sourceUriString)
            compressMealImageUri(application, parsedUri, maxDimensionPx = 512, jpegQuality = 86)
                ?: application.contentResolver.openInputStream(parsedUri)?.use { it.readBytes() }
                ?: throw IllegalArgumentException("Impossible de lire la photo sélectionnée")
        }

        destFile.writeBytes(bytes)
        val storedUri = destFile.toURI().toString()
        userDao.updateAvatarUri(userId, storedUri)
        return storedUri
    }

    companion object {
        private const val AVATARS_DIR = "avatars"
        private val SUPPORTED_LANGUAGES = setOf("fr", "ar", "en")

        /** Normalise le code langue vers une valeur supportée ("fr", "ar", "en"). */
        fun normalizeLanguageCode(code: String?): String {
            val cleaned = code?.trim()?.lowercase() ?: "fr"
            return if (cleaned in SUPPORTED_LANGUAGES) cleaned else "fr"
        }
    }
}
