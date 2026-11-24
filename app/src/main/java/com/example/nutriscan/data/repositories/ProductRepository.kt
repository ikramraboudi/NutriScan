package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.repositories.models.ProductData
import kotlinx.coroutines.flow.Flow

/**
 * Interface du repository pour les produits alimentaires (équivalent de CoinRepository dans Crypto).
 * Orchestre les sources de données (cache mémoire, Room, Open Food Facts) en stratégie offline-first.
 */
interface ProductRepository {

    /**
     * Tente de récupérer un produit depuis le cache mémoire (niveau 1) puis Room (niveau 2).
     */
    suspend fun getCachedProduct(barcode: String): ProductData?

    /**
     * Interroge l'API réseau (niveau 3), persiste le produit dans Room (SSOT), met à jour le cache mémoire et retourne la donnée fraîche.
     */
    suspend fun refreshProduct(barcode: String): ProductData

    /**
     * Recherche textuelle d'aliments via l'API Open Food Facts.
     */
    suspend fun searchProducts(query: String): List<ProductData>

    /**
     * Recherche des alternatives plus saines pour une catégorie donnée.
     */
    suspend fun getAlternatives(category: String, targetGrade: String? = null): List<ProductData>

    /**
     * Flux réactif observant l'historique complet des produits scannés et consultés.
     */
    fun observeScanHistory(): Flow<List<ProductData>>

    /**
     * Supprime un produit de l'historique des scans et du cache.
     */
    suspend fun deleteScanHistoryItem(barcode: String)

    /**
     * Vide intégralement l'historique des scans et le cache.
     */
    suspend fun clearScanHistory()
}
