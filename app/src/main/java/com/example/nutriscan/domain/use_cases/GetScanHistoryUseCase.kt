package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.ProductRepository
import com.example.nutriscan.data.repositories.models.toProduct
import com.example.nutriscan.domain.models.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case d'observation de l'historique des produits scannés ou consultés.
 */
class GetScanHistoryUseCase @Inject constructor(
    private val repository: ProductRepository,
    private val calculateHealthScoreUseCase: CalculateHealthScoreUseCase
) {

    /** Observe l'historique des produits scannés enrichis de leur score santé. */
    operator fun invoke(): Flow<Resource<List<Product>>> = flow {
        emit(Resource.Loading())
        try {
            repository.observeScanHistory().collect { historyDataList ->
                val products = historyDataList.map { data ->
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
                emit(Resource.Success(products))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur lors du chargement de l'historique"))
        }
    }
}
