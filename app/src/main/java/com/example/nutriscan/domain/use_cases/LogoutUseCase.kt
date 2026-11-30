package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case de déconnexion fermant uniquement la session active sans effacer les données Room du compte.
 */
class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /** Déconnecte la session courante sans supprimer les données locales. */
    operator fun invoke(): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            authRepository.logout()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Logout error"))
        }
    }
}
