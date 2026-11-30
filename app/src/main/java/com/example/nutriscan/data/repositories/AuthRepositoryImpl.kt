package com.example.nutriscan.data.repositories

import com.example.nutriscan.common.AuthErrorCode
import com.example.nutriscan.common.AuthException
import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dao.UserDao
import com.example.nutriscan.data.data_sources.local.dto.NutritionGoalEntity
import com.example.nutriscan.data.data_sources.local.dto.SessionEntity
import com.example.nutriscan.data.data_sources.local.dto.UserEntity
import com.example.nutriscan.data.data_sources.local.dto.toUserData
import com.example.nutriscan.data.repositories.models.UserData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.inject.Inject

/**
 * Implémentation locale de AuthRepository utilisant Room (users + sessions) et SHA-256 salé.
 * Garantit qu'une reconnexion restaure intégralement les données existantes sans les écraser.
 */
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sessionDao: SessionDao,
    private val nutritionGoalDao: NutritionGoalDao
) : AuthRepository {

    /** Observe la session active et charge automatiquement l'utilisateur associé. */
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCurrentUser(): Flow<UserData?> {
        return sessionDao.observeActiveUserId().flatMapLatest { activeUserId ->
            if (activeUserId.isNullOrBlank()) {
                flowOf(null)
            } else {
                userDao.observeUserById(activeUserId).map { it?.toUserData() }
            }
        }
    }

    /** Récupère de façon ponctuelle l'utilisateur actuellement connecté. */
    override suspend fun getCurrentUser(): UserData? {
        val activeUserId = sessionDao.getActiveUserId() ?: return null
        return userDao.getUserById(activeUserId)?.toUserData()
    }

    /** Valide les champs, vérifie l'unicité, crée le compte et démarre la session. */
    override suspend fun register(
        fullName: String,
        username: String,
        email: String,
        password: String
    ): UserData {
        val cleanName = fullName.trim()
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()

        if (cleanName.isBlank()) {
            throw AuthException(AuthErrorCode.INVALID_FULL_NAME)
        }
        if (cleanUsername.length < 3 || cleanUsername.any { it.isWhitespace() }) {
            throw AuthException(AuthErrorCode.INVALID_USERNAME)
        }
        if (cleanEmail.isNotBlank() && !isValidEmail(cleanEmail)) {
            throw AuthException(AuthErrorCode.INVALID_EMAIL)
        }
        if (password.length < 6) {
            throw AuthException(AuthErrorCode.WEAK_PASSWORD)
        }

        if (userDao.findByLoginIdentifier(cleanUsername) != null) {
            throw AuthException(AuthErrorCode.ACCOUNT_ALREADY_EXISTS)
        }
        if (cleanEmail.isNotBlank() && userDao.findByLoginIdentifier(cleanEmail) != null) {
            throw AuthException(AuthErrorCode.ACCOUNT_ALREADY_EXISTS)
        }

        val now = System.currentTimeMillis()
        val userId = UUID.randomUUID().toString()
        val entity = UserEntity(
            userId = userId,
            fullName = cleanName,
            username = cleanUsername,
            email = cleanEmail,
            passwordHash = hashPassword(password),
            createdAt = now
        )
        userDao.insertUser(entity)

        // Initialise le profil nutritionnel du compte uniquement s'il n'existe pas encore
        if (nutritionGoalDao.getGoal(userId) == null) {
            val defaultLanguage = nutritionGoalDao.getGoal(Constants.GUEST_USER_ID)?.languageCode ?: "fr"
            nutritionGoalDao.saveGoal(
                NutritionGoalEntity(
                    userId = userId,
                    id = 1,
                    userName = cleanName,
                    languageCode = defaultLanguage
                )
            )
        }

        sessionDao.saveSession(
            SessionEntity(
                id = 1,
                activeUserId = userId,
                updatedAt = now
            )
        )
        return entity.toUserData()
    }

    /** Vérifie les identifiants contre le hash salé et active la session du compte. */
    override suspend fun login(identifier: String, password: String): UserData {
        val cleanIdentifier = identifier.trim()
        if (cleanIdentifier.isBlank()) {
            throw AuthException(AuthErrorCode.EMPTY_IDENTIFIER)
        }
        if (password.isBlank()) {
            throw AuthException(AuthErrorCode.EMPTY_PASSWORD)
        }

        val candidates = userDao.findAllMatchingIdentifierOrName(cleanIdentifier)
            .sortedBy { candidate ->
                when {
                    candidate.username.equals(cleanIdentifier, ignoreCase = true) -> 0
                    candidate.email.isNotBlank() && candidate.email.equals(cleanIdentifier, ignoreCase = true) -> 1
                    else -> 2
                }
            }

        val matched = candidates.firstOrNull { candidate ->
            verifyPassword(password, candidate.passwordHash)
        } ?: throw AuthException(AuthErrorCode.INVALID_CREDENTIALS)

        sessionDao.saveSession(
            SessionEntity(
                id = 1,
                activeUserId = matched.userId,
                updatedAt = System.currentTimeMillis()
            )
        )
        return matched.toUserData()
    }

    /** Ferme la session active dans Room sans toucher aux données du compte. */
    override suspend fun logout() {
        sessionDao.clearSession(System.currentTimeMillis())
    }

    /** Vérifie la syntaxe basique d'une adresse email. */
    private fun isValidEmail(value: String): Boolean {
        val atIndex = value.indexOf('@')
        val dotIndex = value.lastIndexOf('.')
        return atIndex > 0 && dotIndex > atIndex + 1 && dotIndex < value.length - 1 && !value.any { it.isWhitespace() }
    }

    companion object {
        private val secureRandom = SecureRandom()

        /** Génère un sel aléatoire (16 octets) et retourne "selHex:sha256Hex". */
        fun hashPassword(rawPassword: String): String {
            val salt = ByteArray(16)
            secureRandom.nextBytes(salt)
            val saltHex = salt.joinToString("") { "%02x".format(it) }
            val digestHex = sha256Hex("$saltHex:$rawPassword")
            return "$saltHex:$digestHex"
        }

        /** Vérifie un mot de passe contre le hash stocké en comparaison temps constant. */
        fun verifyPassword(rawPassword: String, storedHash: String): Boolean {
            val parts = storedHash.split(":", limit = 2)
            if (parts.size != 2 || parts[0].isBlank() || parts[1].isBlank()) return false
            val computed = sha256Hex("${parts[0]}:$rawPassword")
            return MessageDigest.isEqual(
                computed.toByteArray(Charsets.UTF_8),
                parts[1].toByteArray(Charsets.UTF_8)
            )
        }

        /** Calcule l'empreinte SHA-256 hexadécimale d'une chaîne UTF-8. */
        private fun sha256Hex(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256")
                .digest(input.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
