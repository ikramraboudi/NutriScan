package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case observant le code langue actif de l'application ("fr", "ar", "en").
 */
class ObserveLanguageUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {

    /** Observe en temps réel le code langue actif du profil. */
    operator fun invoke(): Flow<Resource<String>> = flow {
        emit(Resource.Loading())
        try {
            profileRepository.observeLanguageCode().collect { code ->
                emit(Resource.Success(code))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Impossible de charger la langue"))
        }
    }
}
