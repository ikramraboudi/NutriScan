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
 * Use case de recherche d'alternatives plus saines (meilleur Nutri-Score) dans la même catégorie d'aliments.
 */
class GetAlternativesUseCase @Inject constructor(
    private val repository: ProductRepository,
    private val calculateHealthScoreUseCase: CalculateHealthScoreUseCase
) {

    operator fun invoke(category: String, currentNutriScore: String? = null): Flow<Resource<List<Product>>> = flow {
        if (category.isBlank()) {
            emit(Resource.Success(emptyList()))
            return@flow
        }

        try {
            emit(Resource.Loading())

            // Cible les grades strictement meilleurs que le grade actuel
            val targetGrade = when (currentNutriScore?.trim()?.uppercase()) {
                "E", "D" -> "a,b,c"
                "C" -> "a,b"
                "B" -> "a"
                else -> "a,b"
            }

            val alternativesData = repository.getAlternatives(
                category = category,
                targetGrade = targetGrade
            )

            val alternatives = alternativesData.map { data ->
                val score = calculateHealthScoreUseCase(
                    nutriScoreGrade = data.nutriScoreGrade,
                    novaGroup = data.novaGroup,
                    calories = data.calories,
                    sugars = data.sugars,
                    saturatedFat = data.saturatedFat,
                    fiber = data.fiber,
                    proteins = data.proteins
                )
                data.toProduct(score)
            }

            emit(Resource.Success(alternatives))
        } catch (e: HttpException) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur serveur (${e.code()})"))
        } catch (e: IOException) {
            emit(Resource.Error("Vérifiez votre connexion pour charger les alternatives"))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Impossible de récupérer les alternatives"))
        }
    }
}
