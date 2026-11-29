package com.example.nutriscan.data.repositories

import app.cash.turbine.test
import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.models.ProductData
import com.example.nutriscan.domain.models.NutriScore
import com.example.nutriscan.domain.use_cases.CalculateHealthScoreUseCase
import com.example.nutriscan.domain.use_cases.GetAlternativesUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests unitaires vérifiant la détection MIME des images envoyées à l'IA et le ciblage Nutri-Score A des alternatives.
 */
class AlternativesAndImageMimeTest {

    private fun fakeProduct(barcode: String, name: String, nutriScore: String) = ProductData(
        barcode = barcode,
        name = name,
        brands = "Test",
        imageUrl = null,
        thumbnailSmallUrl = null,
        quantity = "100g",
        servingSize = "100g",
        nutriScoreGrade = nutriScore,
        novaGroup = 1,
        ingredientsText = "",
        allergens = emptyList(),
        categories = listOf("breakfast"),
        calories = 150.0,
        proteins = 5.0,
        carbs = 25.0,
        sugars = 2.0,
        fat = 2.0,
        saturatedFat = 0.5,
        fiber = 4.0,
        salt = 0.1
    )

    @Test
    fun `detectImageMimeType detects PNG, WebP and JPEG accurately`() {
        val pngHeader = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        val webpHeader = "RIFF1234WEBP".toByteArray(Charsets.US_ASCII)
        val jpegHeader = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte())

        assertEquals("image/png", FoodAnalysisRepositoryImpl.detectImageMimeType(pngHeader))
        assertEquals("image/webp", FoodAnalysisRepositoryImpl.detectImageMimeType(webpHeader))
        assertEquals("image/jpeg", FoodAnalysisRepositoryImpl.detectImageMimeType(jpegHeader))
    }

    @Test
    fun `getAlternatives for Nutri-Score A requests only grade a and excludes non-A products`() = runTest {
        val repo = mockk<ProductRepository>()
        val useCase = GetAlternativesUseCase(repo, CalculateHealthScoreUseCase())

        val prodA = fakeProduct(barcode = "111", name = "Avoine A", nutriScore = "A")
        val prodB = fakeProduct(barcode = "222", name = "Céréales B", nutriScore = "B")
        val selfA = fakeProduct(barcode = "000", name = "Produit courant", nutriScore = "A")

        coEvery { repo.getAlternatives("breakfast", "a") } returns listOf(selfA, prodA, prodB)

        useCase(category = "breakfast", currentNutriScore = "A", currentBarcode = "000").test {
            assertTrue(awaitItem() is Resource.Loading)
            val success = awaitItem()
            assertTrue(success is Resource.Success)
            val list = success.data!!
            assertEquals(1, list.size)
            assertEquals("111", list.first().barcode)
            assertEquals(NutriScore.A, list.first().nutriScore)
            awaitComplete()
        }

        coVerify(exactly = 1) { repo.getAlternatives("breakfast", "a") }
    }
}
