package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case enregistrant le choix de langue de l'utilisateur dans la base locale.
 */
class SetLanguageUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {

    /** Sauvegarde le code langue choisi ("fr", "ar", "en") dans Room. */
    operator fun invoke(languageCode: String): Flow<Resource<Unit>> = flow {
        try {
            emit(Resource.Loading())
            profileRepository.saveLanguageCode(languageCode)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Impossible de sauvegarder la langue"))
        }
    }
}
