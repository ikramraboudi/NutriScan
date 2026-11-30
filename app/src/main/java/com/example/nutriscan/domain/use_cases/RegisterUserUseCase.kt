package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.AuthErrorCode
import com.example.nutriscan.common.AuthException
import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.AuthRepository
import com.example.nutriscan.data.repositories.models.toUser
import com.example.nutriscan.domain.models.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case d'inscription créant un nouveau compte local isolé et ouvrant la session.
 */
class RegisterUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /** Vérifie la confirmation du mot de passe puis crée un compte utilisateur isolé. */
    operator fun invoke(
        fullName: String,
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        try {
            if (password != confirmPassword) {
                throw AuthException(AuthErrorCode.PASSWORD_MISMATCH)
            }
            val created = authRepository.register(
                fullName = fullName,
                username = username,
                email = email,
                password = password
            )
            emit(Resource.Success(created.toUser()))
        } catch (e: AuthException) {
            emit(Resource.Error(e.errorCode.name))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: AuthErrorCode.ACCOUNT_ALREADY_EXISTS.name))
        }
    }
}
