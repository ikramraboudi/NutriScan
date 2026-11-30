package com.example.nutriscan.domain.use_cases

import app.cash.turbine.test
import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.ProductRepository
import com.example.nutriscan.data.repositories.models.ProductData
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

/**
 * Tests unitaires de récupération d'un produit par code-barres avec stratégie offline-first et Turbine.
 */
class GetProductByBarcodeUseCaseTest {

    private lateinit var productRepository: ProductRepository
    private lateinit var calculateHealthScoreUseCase: CalculateHealthScoreUseCase
    private lateinit var getProductByBarcodeUseCase: GetProductByBarcodeUseCase

    private val sampleProductData = ProductData(
        barcode = "3017620422003",
        name = "Nutella",
        brands = "Ferrero",
        imageUrl = "https://example.com/img.jpg",
        thumbnailSmallUrl = "https://example.com/thumb.jpg",
        quantity = "400g",
        servingSize = "15g",
        nutriScoreGrade = "e",
        novaGroup = 4,
        ingredientsText = "Sucre, huile de palme, noisettes...",
        allergens = listOf("milk"),
        categories = listOf("Spreads"),
        calories = 539.0,
        proteins = 6.3,
        carbs = 57.5,
        sugars = 56.3,
        fat = 30.9,
        saturatedFat = 10.6,
        fiber = 3.0,
        salt = 0.107
    )

    @Before
    fun setUp() {
        productRepository = mockk()
        calculateHealthScoreUseCase = CalculateHealthScoreUseCase()
        getProductByBarcodeUseCase = GetProductByBarcodeUseCase(
            repository = productRepository,
            calculateHealthScoreUseCase = calculateHealthScoreUseCase
        )
    }

    @Test
    fun `when network succeeds without cache, emits Loading then Success`() = runTest {
        coEvery { productRepository.getCachedProduct("3017620422003") } returns null
        coEvery { productRepository.refreshProduct("3017620422003") } returns sampleProductData

        getProductByBarcodeUseCase("3017620422003").test {
            // 1. Premier événement : Loading initial
            val first = awaitItem()
            assertTrue(first is Resource.Loading && first.data == null)

            // 2. Deuxième événement : Success avec le produit frais
            val second = awaitItem()
            assertTrue(second is Resource.Success)
            assertEquals("3017620422003", second.data?.barcode)
            assertEquals("Nutella", second.data?.name)

            awaitComplete()
        }
    }

    @Test
    fun `when cached data is present and network succeeds, emits Loading, Loading with cache, then Success`() = runTest {
        coEvery { productRepository.getCachedProduct("3017620422003") } returns sampleProductData
        coEvery { productRepository.refreshProduct("3017620422003") } returns sampleProductData.copy(name = "Nutella New Recipe")

        getProductByBarcodeUseCase("3017620422003").test {
            val first = awaitItem()
            assertTrue(first is Resource.Loading && first.data == null)

            val second = awaitItem()
            assertTrue(second is Resource.Loading && second.data != null)
            assertEquals("Nutella", second.data?.name)

            val third = awaitItem()
            assertTrue(third is Resource.Success)
            assertEquals("Nutella New Recipe", third.data?.name)

            awaitComplete()
        }
    }

    @Test
    fun `when network fails but cache exists, falls back to Success with cached data`() = runTest {
        coEvery { productRepository.getCachedProduct("3017620422003") } returns sampleProductData
        coEvery { productRepository.refreshProduct("3017620422003") } throws IOException("No internet connection")

        getProductByBarcodeUseCase("3017620422003").test {
            val first = awaitItem()
            assertTrue(first is Resource.Loading && first.data == null)

            val second = awaitItem()
            assertTrue(second is Resource.Loading && second.data != null)

            val third = awaitItem()
            assertTrue(third is Resource.Success)
            assertEquals("Nutella", third.data?.name)
            assertEquals(GetProductByBarcodeUseCase.CACHE_OFFLINE_MESSAGE, third.message)

            awaitComplete()
        }
    }

    @Test
    fun `when network fails and no cache exists, emits Resource Error`() = runTest {
        coEvery { productRepository.getCachedProduct("9999999999999") } returns null
        coEvery { productRepository.refreshProduct("9999999999999") } throws IOException("ConnectException")

        getProductByBarcodeUseCase("9999999999999").test {
            val first = awaitItem()
            assertTrue(first is Resource.Loading && first.data == null)

            val second = awaitItem()
            assertTrue(second is Resource.Error)
            assertEquals("Vérifiez votre connexion internet", second.message)

            awaitComplete()
        }
    }

    /** Vérifie que le chargement depuis la recherche ne marque pas le produit comme scanné. */
    @Test
    fun `when invoked from search without scan flag, refreshProduct keeps isScanned false`() = runTest {
        coEvery { productRepository.getCachedProduct("3017620422003") } returns sampleProductData
        coEvery { productRepository.refreshProduct("3017620422003", isScanned = false) } returns sampleProductData

        getProductByBarcodeUseCase("3017620422003", isScanned = false).test {
            assertTrue(awaitItem() is Resource.Loading)
            assertTrue(awaitItem() is Resource.Loading)
            assertTrue(awaitItem() is Resource.Success)
            awaitComplete()
        }

        coVerify(exactly = 0) { productRepository.markProductAsScanned(any()) }
        coVerify(exactly = 1) { productRepository.refreshProduct("3017620422003", isScanned = false) }
    }

    /** Vérifie qu'un scan caméra hors ligne d'un produit en cache le promeut dans l'historique des scans. */
    @Test
    fun `when scanned offline with cached product, marks product as scanned before offline fallback`() = runTest {
        coEvery { productRepository.getCachedProduct("3017620422003") } returns sampleProductData
        coEvery { productRepository.markProductAsScanned("3017620422003") } just Runs
        coEvery { productRepository.refreshProduct("3017620422003", isScanned = true) } throws IOException("Offline")

        getProductByBarcodeUseCase("3017620422003", isScanned = true).test {
            assertTrue(awaitItem() is Resource.Loading)
            assertTrue(awaitItem() is Resource.Loading)
            val fallback = awaitItem()
            assertTrue(fallback is Resource.Success)
            assertEquals(GetProductByBarcodeUseCase.CACHE_OFFLINE_MESSAGE, fallback.message)
            awaitComplete()
        }

        coVerify(exactly = 1) { productRepository.markProductAsScanned("3017620422003") }
        coVerify(exactly = 1) { productRepository.refreshProduct("3017620422003", isScanned = true) }
    }
}
