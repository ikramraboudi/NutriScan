package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.ProductRepository
import com.example.nutriscan.data.repositories.models.toProduct
import com.example.nutriscan.domain.models.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

/**
 * Use case de récupération d'un produit par code-barres suivant la stratégie Offline-first :
 * 1. Émet Loading
 * 2. Si un cache existe (RAM ou Room), émet Loading(data = produitEnCache) immédiatement pour la réactivité UI
 * 3. Tente le rafraîchissement réseau -> Success(produitFrais)
 * 4. En cas d'erreur réseau, sert le cache local en Success, ou Error si aucun cache n'existe.
 */
class GetProductByBarcodeUseCase @Inject constructor(
    private val repository: ProductRepository,
    private val calculateHealthScoreUseCase: CalculateHealthScoreUseCase
) {

    /** Lit le cache RAM/Room puis rafraîchit sur Open Food Facts (avec repli hors-ligne). */
    operator fun invoke(barcode: String, isScanned: Boolean = false): Flow<Resource<Product>> = flow {
        emit(Resource.Loading())

        // Vérification immédiate du cache (Mémoire puis Disque Room)
        val cachedData = repository.getCachedProduct(barcode)
        if (cachedData != null) {
            if (isScanned) {
                repository.markProductAsScanned(barcode)
            }
            val cachedScore = calculateHealthScoreUseCase(
                nutriScoreGrade = cachedData.nutriScoreGrade,
                novaGroup = cachedData.novaGroup,
                calories = cachedData.calories,
                sugars = cachedData.sugars,
                saturatedFat = cachedData.saturatedFat,
                fiber = cachedData.fiber,
                proteins = cachedData.proteins
            )
            // Émission immédiate pour affichage sans attendre le réseau
            emit(Resource.Loading(data = cachedData.toProduct(cachedScore)))
        }

        try {
            // Requête réseau + mise à jour automatique de Room et de la mémoire par le repository
            val freshData = repository.refreshProduct(barcode, isScanned = isScanned)
            val freshScore = calculateHealthScoreUseCase(
                nutriScoreGrade = freshData.nutriScoreGrade,
                novaGroup = freshData.novaGroup,
                calories = freshData.calories,
                sugars = freshData.sugars,
                saturatedFat = freshData.saturatedFat,
                fiber = freshData.fiber,
                proteins = freshData.proteins
            )
            emit(Resource.Success(freshData.toProduct(freshScore)))
        } catch (e: HttpException) {
            if (cachedData != null) {
                val score = calculateHealthScoreUseCase(
                    cachedData.nutriScoreGrade, cachedData.novaGroup,
                    cachedData.calories, cachedData.sugars,
                    cachedData.saturatedFat, cachedData.fiber, cachedData.proteins
                )
                emit(Resource.Success(cachedData.toProduct(score), message = CACHE_OFFLINE_MESSAGE))
            } else {
                emit(Resource.Error(e.localizedMessage ?: "Erreur serveur Open Food Facts (${e.code()})"))
            }
        } catch (e: IOException) {
            if (cachedData != null) {
                val score = calculateHealthScoreUseCase(
                    cachedData.nutriScoreGrade, cachedData.novaGroup,
                    cachedData.calories, cachedData.sugars,
                    cachedData.saturatedFat, cachedData.fiber, cachedData.proteins
                )
                emit(Resource.Success(cachedData.toProduct(score), message = CACHE_OFFLINE_MESSAGE))
            } else {
                emit(Resource.Error("Vérifiez votre connexion internet"))
            }
        } catch (e: Exception) {
            if (cachedData != null) {
                val score = calculateHealthScoreUseCase(
                    cachedData.nutriScoreGrade, cachedData.novaGroup,
                    cachedData.calories, cachedData.sugars,
                    cachedData.saturatedFat, cachedData.fiber, cachedData.proteins
                )
                emit(Resource.Success(cachedData.toProduct(score), message = CACHE_OFFLINE_MESSAGE))
            } else {
                emit(Resource.Error(e.localizedMessage ?: "Produit introuvable"))
            }
        }
    }

    companion object {
        const val CACHE_OFFLINE_MESSAGE = "CACHE_OFFLINE"
    }
}
