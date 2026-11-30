package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case enregistrant ou supprimant la photo de profil de l'utilisateur connecté.
 */
class UpdateProfilePhotoUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    /** Copie localement la nouvelle photo de profil ou supprime l'existante si null. */
    operator fun invoke(sourceUriString: String?): Flow<Resource<String?>> = flow {
        emit(Resource.Loading())
        try {
            val savedUri = profileRepository.updateProfilePhoto(sourceUriString)
            emit(Resource.Success(savedUri))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Impossible de mettre à jour la photo"))
        }
    }
}
