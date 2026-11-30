package com.example.nutriscan.data.repositories

import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.data_sources.local.ProductMemoryCache
import com.example.nutriscan.data.data_sources.local.dao.ProductDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dto.toProductData
import com.example.nutriscan.data.data_sources.local.dto.toProductEntity
import com.example.nutriscan.data.data_sources.remote.OpenFoodFactsApi
import com.example.nutriscan.data.data_sources.remote.dto.toProductData
import com.example.nutriscan.data.repositories.models.ProductData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

/**
 * Implémentation du repository des produits alimentaires suivant la stratégie de cache Offline-First :
 * 1. Mémoire (ProductMemoryCache) : réponse instantanée si présent (clé par userId)
 * 2. Disque (Room - ProductDao) : disponible sans connexion et isolé par utilisateur
 * 3. Réseau (OpenFoodFactsApi) : écrit dans Room (Single Source of Truth), puis relu et copié en mémoire.
 */
class ProductRepositoryImpl @Inject constructor(
    private val api: OpenFoodFactsApi,
    private val productDao: ProductDao,
    private val memoryCache: ProductMemoryCache,
    private val sessionDao: SessionDao
) : ProductRepository {

    /** Retourne l'utilisateur actif ou "guest". */
    private suspend fun activeUserId(): String =
        sessionDao.getActiveUserId() ?: Constants.GUEST_USER_ID

    /** Construit la clé de cache RAM isolée par utilisateur. */
    private fun cacheKey(userId: String, barcode: String): String = "$userId:$barcode"

    /** Cherche le produit en RAM (L1) puis dans Room (L2). */
    override suspend fun getCachedProduct(barcode: String): ProductData? {
        val userId = activeUserId()
        val key = cacheKey(userId, barcode)

        // Niveau 1 : Cache mémoire
        val inMemory = memoryCache.get(key)
        if (inMemory != null) {
            return inMemory
        }

        // Niveau 2 : Base locale Room
        val fromDb = productDao.getProductByBarcode(userId, barcode)?.toProductData()
        if (fromDb != null) {
            memoryCache.put(key, fromDb)
            return fromDb
        }

        return null
    }

    /** Récupère le produit sur Open Food Facts (L3), l'enregistre dans Room (SSOT) puis en RAM. */
    override suspend fun refreshProduct(barcode: String, isScanned: Boolean): ProductData {
        val userId = activeUserId()
        val key = cacheKey(userId, barcode)

        // Niveau 3 : Réseau Open Food Facts
        val response = api.getProductByBarcode(barcode)
        val productDto = response.product
            ?: throw IOException("Produit non trouvé sur Open Food Facts ($barcode)")

        val freshData = productDto.toProductData()
        val existingEntity = productDao.getProductByBarcode(userId, barcode)
        // Une consultation via recherche ne doit jamais rétrograder un produit déjà scanné ni polluer les scans
        val effectiveIsScanned = isScanned || (existingEntity?.isScanned == true)
        val effectiveScannedAt = if (isScanned || existingEntity == null) {
            System.currentTimeMillis()
        } else {
            existingEntity.scannedAt
        }

        // Room est la source unique de vérité : on écrit dans Room puis on relit
        productDao.insertProduct(
            freshData.toProductEntity(
                scannedAt = effectiveScannedAt,
                isScanned = effectiveIsScanned,
                userId = userId
            )
        )
        val persisted = productDao.getProductByBarcode(userId, barcode)?.toProductData() ?: freshData

        // Mise à jour du cache mémoire
        memoryCache.put(key, persisted)

        return persisted
    }

    /** Marque un produit déjà présent dans Room comme scanné pour l'utilisateur actif. */
    override suspend fun markProductAsScanned(barcode: String) {
        val userId = activeUserId()
        productDao.markProductAsScanned(
            userId = userId,
            barcode = barcode,
            scannedAt = System.currentTimeMillis()
        )
    }

    /** Recherche en ligne avec persistance locale et fallback SQL hors-ligne sur IOException. */
    override suspend fun searchProducts(query: String): List<ProductData> {
        val userId = activeUserId()
        return try {
            val response = api.searchProducts(searchTerms = query)
            val products = response.products?.map { it.toProductData() } ?: emptyList()

            // Persistance sur disque des résultats de recherche (sans polluer l'historique des scans)
            val validEntities = products
                .filter { it.barcode.isNotBlank() }
                .map { it.toProductEntity(isScanned = false, userId = userId) }
            if (validEntities.isNotEmpty()) {
                productDao.insertProductsIfAbsent(validEntities)
            }

            // Mise en cache mémoire des résultats pour navigation rapide
            products.forEach { product ->
                if (product.barcode.isNotBlank()) {
                    memoryCache.put(cacheKey(userId, product.barcode), product)
                }
            }
            products
        } catch (e: IOException) {
            // Fallback hors-ligne sur les produits déjà stockés dans Room pour cet utilisateur
            val localMatches = productDao.searchLocalProducts(userId, query).map { it.toProductData() }
            if (localMatches.isNotEmpty()) {
                localMatches.forEach { product ->
                    if (product.barcode.isNotBlank()) {
                        memoryCache.put(cacheKey(userId, product.barcode), product)
                    }
                }
                localMatches
            } else {
                throw e
            }
        }
    }

    /** Récupère des alternatives plus saines via Open Food Facts pour une catégorie. */
    override suspend fun getAlternatives(category: String, targetGrade: String?): List<ProductData> {
        val response = api.getAlternatives(
            categoriesTagsEn = category,
            nutritionGradesTags = targetGrade
        )
        return response.products?.map { it.toProductData() } ?: emptyList()
    }

    /** Observe l'historique des produits scannés pour l'utilisateur actif. */
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeScanHistory(): Flow<List<ProductData>> {
        return sessionDao.observeActiveUserId().flatMapLatest { activeId ->
            val userId = activeId ?: Constants.GUEST_USER_ID
            productDao.observeScanHistory(userId).map { entities ->
                entities.map { it.toProductData() }
            }
        }
    }

    /** Supprime un produit de l'historique Room et du cache mémoire. */
    override suspend fun deleteScanHistoryItem(barcode: String) {
        val userId = activeUserId()
        productDao.deleteProduct(userId, barcode)
        memoryCache.remove(cacheKey(userId, barcode))
    }

    /** Purge l'historique produits Room et RAM de l'utilisateur actif. */
    override suspend fun clearScanHistory() {
        val userId = activeUserId()
        productDao.clearAllProducts(userId)
        memoryCache.removeByPrefix("$userId:")
    }
}
