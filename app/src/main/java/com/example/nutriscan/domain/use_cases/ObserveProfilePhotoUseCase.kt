package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Use case observant l'URI persistée de la photo de profil de l'utilisateur connecté.
 */
class ObserveProfilePhotoUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    /** Observe l'URI locale de la photo de profil active. */
    operator fun invoke(): Flow<Resource<String?>> =
        profileRepository.observeAvatarUri()
            .map<String?, Resource<String?>> { uri -> Resource.Success(uri) }
            .catch { e -> emit(Resource.Error(e.localizedMessage ?: "Erreur lecture avatar")) }
}
