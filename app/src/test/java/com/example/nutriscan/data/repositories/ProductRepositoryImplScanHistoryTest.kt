package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.data_sources.local.ProductMemoryCache
import com.example.nutriscan.data.data_sources.local.dao.ProductDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dto.ProductEntity
import com.example.nutriscan.data.data_sources.local.dto.SessionEntity
import com.example.nutriscan.data.data_sources.remote.OpenFoodFactsApi
import com.example.nutriscan.data.data_sources.remote.dto.ProductDto
import com.example.nutriscan.data.data_sources.remote.dto.ProductResponseDto
import com.example.nutriscan.data.data_sources.remote.dto.SearchResponseDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

/**
 * Vérifie que seul l'historique des produits réellement scannés (isScanned = 1) alimente observeScanHistory(),
 * tout en conservant le cache Room des produits recherchés (isScanned = 0) pour le mode hors ligne.
 */
class ProductRepositoryImplScanHistoryTest {

    private class InMemoryProductDao : ProductDao {
        private val rows = linkedMapOf<Pair<String, String>, ProductEntity>()
        private val stream = MutableStateFlow<List<ProductEntity>>(emptyList())

        fun rawEntity(userId: String, barcode: String): ProductEntity? = rows[userId to barcode]

        override suspend fun getProductByBarcode(userId: String, barcode: String): ProductEntity? =
            rows[userId to barcode]

        override suspend fun insertProduct(product: ProductEntity) {
            rows[product.userId to product.barcode] = product
            stream.value = rows.values.toList()
        }

        override suspend fun insertProductsIfAbsent(products: List<ProductEntity>) {
            products.forEach { product ->
                if (!rows.containsKey(product.userId to product.barcode)) {
                    rows[product.userId to product.barcode] = product
                }
            }
            stream.value = rows.values.toList()
        }

        override suspend fun markProductAsScanned(userId: String, barcode: String, scannedAt: Long) {
            val existing = rows[userId to barcode] ?: return
            rows[userId to barcode] = existing.copy(isScanned = true, scannedAt = scannedAt)
            stream.value = rows.values.toList()
        }

        override fun observeScanHistory(userId: String): Flow<List<ProductEntity>> =
            stream.map { list ->
                list.filter { it.userId == userId && it.isScanned }
                    .sortedByDescending { it.scannedAt }
            }

        override suspend fun searchLocalProducts(userId: String, query: String): List<ProductEntity> =
            rows.values
                .filter {
                    it.userId == userId &&
                        (it.name.contains(query, ignoreCase = true) ||
                            it.brands.contains(query, ignoreCase = true))
                }
                .sortedByDescending { it.scannedAt }

        override suspend fun deleteProduct(userId: String, barcode: String) {
            rows.remove(userId to barcode)
            stream.value = rows.values.toList()
        }

        override suspend fun clearAllProducts(userId: String) {
            rows.keys.removeAll { it.first == userId }
            stream.value = rows.values.toList()
        }
    }

    private class InMemorySessionDao(initialUserId: String = "user-a") : SessionDao {
        private val activeUser = MutableStateFlow<String?>(initialUserId)

        override fun observeActiveUserId(): Flow<String?> = activeUser

        override suspend fun getActiveUserId(): String? = activeUser.value

        override suspend fun saveSession(session: SessionEntity) {
            activeUser.value = session.activeUserId
        }

        override suspend fun clearSession(timestamp: Long) {
            activeUser.value = null
        }
    }

    private lateinit var api: OpenFoodFactsApi
    private lateinit var productDao: InMemoryProductDao
    private lateinit var sessionDao: InMemorySessionDao
    private lateinit var memoryCache: ProductMemoryCache
    private lateinit var repository: ProductRepositoryImpl

    private fun dto(barcode: String, name: String) = ProductDto(
        code = barcode,
        product_name = name,
        brands = "NutriBrand",
        nutriscore_grade = "b"
    )

    @Before
    fun setUp() {
        api = mockk()
        productDao = InMemoryProductDao()
        sessionDao = InMemorySessionDao("user-a")
        memoryCache = ProductMemoryCache()
        repository = ProductRepositoryImpl(api, productDao, memoryCache, sessionDao)
    }

    /** Vérifie qu'un produit recherché et consulté est gardé hors ligne mais n'apparaît jamais dans l'historique des scans. */
    @Test
    fun `searched and viewed products stay in offline cache but never appear in scan history`() = runTest {
        val searchItem = dto("111111", "Yaourt Nature")
        coEvery { api.searchProducts(searchTerms = "Yaourt") } returns SearchResponseDto(products = listOf(searchItem))
        coEvery { api.getProductByBarcode("111111") } returns ProductResponseDto(code = "111111", product = searchItem)

        repository.searchProducts("Yaourt")
        repository.refreshProduct("111111", isScanned = false)

        // Persiste bien dans Room (isScanned = false) et reste disponible hors ligne
        val stored = productDao.rawEntity("user-a", "111111")
        assertNotNull(stored)
        assertEquals(false, stored!!.isScanned)
        memoryCache.clear()
        assertNotNull(repository.getCachedProduct("111111"))

        coEvery { api.searchProducts(searchTerms = "Yaourt") } throws IOException("Offline")
        assertEquals(listOf("111111"), repository.searchProducts("Yaourt").map { it.barcode })

        // Mais n'apparaît jamais dans l'historique des produits scannés
        assertTrue(repository.observeScanHistory().first().isEmpty())
    }

    /** Vérifie qu'un produit scanné apparaît dans l'historique et survit à une consultation ultérieure par recherche. */
    @Test
    fun `scanned product appears in scan history and keeps isScanned when reopened from search`() = runTest {
        val scannedDto = dto("222222", "Lait Avoine")
        coEvery { api.getProductByBarcode("222222") } returns ProductResponseDto(code = "222222", product = scannedDto)

        repository.refreshProduct("222222", isScanned = true)
        assertEquals(listOf("222222"), repository.observeScanHistory().first().map { it.barcode })

        // Consultation ultérieure via recherche : isScanned reste true
        repository.refreshProduct("222222", isScanned = false)
        assertEquals(true, productDao.rawEntity("user-a", "222222")?.isScanned)
        assertEquals(listOf("222222"), repository.observeScanHistory().first().map { it.barcode })
    }

    /** Vérifie qu'un produit d'abord recherché devient visible dans l'historique s'il est ensuite scanné (y compris hors ligne). */
    @Test
    fun `previously searched product is promoted when scanned and isolated per user`() = runTest {
        val searchedDto = dto("333333", "Muesli Bio")
        coEvery { api.searchProducts(searchTerms = "Muesli") } returns SearchResponseDto(products = listOf(searchedDto))
        repository.searchProducts("Muesli")
        assertTrue(repository.observeScanHistory().first().isEmpty())

        // Scan caméra hors ligne du produit déjà en cache
        repository.markProductAsScanned("333333")
        assertEquals(listOf("333333"), repository.observeScanHistory().first().map { it.barcode })

        // Isolation utilisateur : user-b ne voit pas les scans de user-a
        sessionDao.saveSession(SessionEntity(activeUserId = "user-b"))
        assertTrue(repository.observeScanHistory().first().isEmpty())
    }
}
