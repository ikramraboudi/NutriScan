package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.FoodAnalysisRepository
import com.example.nutriscan.data.repositories.models.toDetectedFood
import com.example.nutriscan.domain.models.DetectedFood
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

/**
 * Use case de reconnaissance d'un plat par photo via l'IA de vision Gemini.
 */
class AnalyzeMealPhotoUseCase @Inject constructor(
    private val repository: FoodAnalysisRepository
) {

    /** Envoie les octets image vers Gemini Vision et retourne les aliments détectés. */
    operator fun invoke(imageBytes: ByteArray): Flow<Resource<List<DetectedFood>>> = flow {
        if (imageBytes.isEmpty()) {
            emit(Resource.Error("Aucune image fournie"))
            return@flow
        }

        try {
            emit(Resource.Loading())
            val detectedData = repository.analyzeMealPhoto(imageBytes)
            val domainFoods = detectedData.map { it.toDetectedFood() }
            emit(Resource.Success(domainFoods))
        } catch (e: HttpException) {
            val serverBody = try {
                e.response()?.errorBody()?.string()?.trim()
            } catch (_: Exception) {
                null
            }
            val message = if (!serverBody.isNullOrBlank()) {
                "Erreur serveur IA (${e.code()}) : $serverBody"
            } else {
                e.localizedMessage ?: "Erreur serveur IA (${e.code()})"
            }
            emit(Resource.Error(message))
        } catch (e: IOException) {
            emit(Resource.Error(e.localizedMessage ?: "Vérifiez votre connexion internet pour l'analyse IA"))
        } catch (e: IllegalStateException) {
            emit(Resource.Error(e.message ?: "Configuration requise pour l'IA"))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Impossible d'identifier les aliments sur cette photo"))
        }
    }
}
