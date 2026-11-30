package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.data.repositories.ProductRepository
import javax.inject.Inject

/**
 * Use case supprimant un produit de l'historique des scans et du cache local.
 */
class DeleteScanHistoryItemUseCase @Inject constructor(
    private val repository: ProductRepository
) {

    /** Supprime un produit de l'historique des scans et du cache RAM. */
    suspend operator fun invoke(barcode: String) {
        repository.deleteScanHistoryItem(barcode)
    }
}
