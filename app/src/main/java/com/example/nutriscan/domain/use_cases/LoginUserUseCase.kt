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
 * Use case de connexion vérifiant les identifiants et restaurant la session du compte existant.
 */
class LoginUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /** Authentifie l'utilisateur et mappe AuthException en code d'erreur UI. */
    operator fun invoke(
        identifier: String,
        password: String
    ): Flow<Resource<User>> = flow {
        emit(Resource.Loading())
        try {
            val user = authRepository.login(
                identifier = identifier,
                password = password
            )
            emit(Resource.Success(user.toUser()))
        } catch (e: AuthException) {
            emit(Resource.Error(e.errorCode.name))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: AuthErrorCode.INVALID_CREDENTIALS.name))
        }
    }
}
