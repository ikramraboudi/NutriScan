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
 * Use case de recherche manuelle d'aliments par mot-clé.
 */
class SearchProductsUseCase @Inject constructor(
    private val repository: ProductRepository,
    private val calculateHealthScoreUseCase: CalculateHealthScoreUseCase
) {

    /** Recherche les produits par mot-clé (>= 2 car.) et calcule leur HealthScore. */
    operator fun invoke(query: String): Flow<Resource<List<Product>>> = flow {
        if (query.trim().length < 2) {
            emit(Resource.Success(emptyList()))
            return@flow
        }

        try {
            emit(Resource.Loading())
            val productDataList = repository.searchProducts(query.trim())
            val domainProducts = productDataList.map { data ->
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
            emit(Resource.Success(domainProducts))
        } catch (e: HttpException) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur serveur lors de la recherche (${e.code()})"))
        } catch (e: IOException) {
            emit(Resource.Error("Vérifiez votre connexion internet pour effectuer une recherche"))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Une erreur inattendue est survenue"))
        }
    }
}
