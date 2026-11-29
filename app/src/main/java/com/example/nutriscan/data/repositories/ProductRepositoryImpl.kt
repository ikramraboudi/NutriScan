package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.data_sources.local.ProductMemoryCache
import com.example.nutriscan.data.data_sources.local.dao.ProductDao
import com.example.nutriscan.data.data_sources.local.dto.toProductData
import com.example.nutriscan.data.data_sources.local.dto.toProductEntity
import com.example.nutriscan.data.data_sources.remote.OpenFoodFactsApi
import com.example.nutriscan.data.data_sources.remote.dto.toProductData
import com.example.nutriscan.data.repositories.models.ProductData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

/**
 * Implémentation du repository des produits alimentaires suivant la stratégie de cache Offline-First :
 * 1. Mémoire (ProductMemoryCache) : réponse instantanée si présent
 * 2. Disque (Room - ProductDao) : disponible sans connexion
 * 3. Réseau (OpenFoodFactsApi) : écrit dans Room (Single Source of Truth), puis relu et copié en mémoire.
 */
class ProductRepositoryImpl @Inject constructor(
    private val api: OpenFoodFactsApi,
    private val productDao: ProductDao,
    private val memoryCache: ProductMemoryCache
) : ProductRepository {

    override suspend fun getCachedProduct(barcode: String): ProductData? {
        // Niveau 1 : Cache mémoire
        val inMemory = memoryCache.get(barcode)
        if (inMemory != null) {
            return inMemory
        }

        // Niveau 2 : Base locale Room
        val fromDb = productDao.getProductByBarcode(barcode)?.toProductData()
        if (fromDb != null) {
            memoryCache.put(barcode, fromDb)
            return fromDb
        }

        return null
    }

    override suspend fun refreshProduct(barcode: String): ProductData {
        // Niveau 3 : Réseau Open Food Facts
        val response = api.getProductByBarcode(barcode)
        val productDto = response.product
            ?: throw IOException("Produit non trouvé sur Open Food Facts ($barcode)")

        val freshData = productDto.toProductData()

        // Room est la source unique de vérité : on écrit dans Room puis on relit
        productDao.insertProduct(freshData.toProductEntity(isScanned = true))
        val persisted = productDao.getProductByBarcode(barcode)?.toProductData() ?: freshData

        // Mise à jour du cache mémoire
        memoryCache.put(barcode, persisted)

        return persisted
    }

    override suspend fun searchProducts(query: String): List<ProductData> {
        return try {
            val response = api.searchProducts(searchTerms = query)
            val products = response.products?.map { it.toProductData() } ?: emptyList()

            // Persistance sur disque des résultats de recherche (sans polluer l'historique des scans)
            val validEntities = products
                .filter { it.barcode.isNotBlank() }
                .map { it.toProductEntity(isScanned = false) }
            if (validEntities.isNotEmpty()) {
                productDao.insertProductsIfAbsent(validEntities)
            }

            // Mise en cache mémoire des résultats pour navigation rapide
            products.forEach { product ->
                if (product.barcode.isNotBlank()) {
                    memoryCache.put(product.barcode, product)
                }
            }
            products
        } catch (e: IOException) {
            // Fallback hors-ligne sur les produits déjà stockés dans Room
            val localMatches = productDao.searchLocalProducts(query).map { it.toProductData() }
            if (localMatches.isNotEmpty()) {
                localMatches.forEach { product ->
                    if (product.barcode.isNotBlank()) {
                        memoryCache.put(product.barcode, product)
                    }
                }
                localMatches
            } else {
                throw e
            }
        }
    }

    override suspend fun getAlternatives(category: String, targetGrade: String?): List<ProductData> {
        val response = api.getAlternatives(
            categoriesTagsEn = category,
            nutritionGradesTags = targetGrade
        )
        return response.products?.map { it.toProductData() } ?: emptyList()
    }

    override fun observeScanHistory(): Flow<List<ProductData>> {
        return productDao.observeScanHistory().map { entities ->
            entities.map { it.toProductData() }
        }
    }

    override suspend fun deleteScanHistoryItem(barcode: String) {
        productDao.deleteProduct(barcode)
        memoryCache.remove(barcode)
    }

    override suspend fun clearScanHistory() {
        productDao.clearAllProducts()
        memoryCache.clear()
    }
}
