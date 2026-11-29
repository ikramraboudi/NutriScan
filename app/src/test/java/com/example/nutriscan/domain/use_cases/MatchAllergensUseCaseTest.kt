package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.domain.models.NutriScore
import com.example.nutriscan.domain.models.Nutriments
import com.example.nutriscan.domain.models.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests unitaires vérifiant la correspondance entre libellés d'allergies FR du profil
 * et les tags Open Food Facts (en:milk, en:nuts, etc.) / ingrédients.
 */
class MatchAllergensUseCaseTest {

    private lateinit var matchAllergensUseCase: MatchAllergensUseCase

    @Before
    fun setUp() {
        matchAllergensUseCase = MatchAllergensUseCase()
    }

    @Test
    fun `matches French profile allergies against English Open Food Facts tags`() {
        val product = Product(
            barcode = "3017620422003",
            name = "Pâte à tartiner",
            brands = "Test",
            imageUrl = null,
            thumbnailSmallUrl = null,
            quantity = "400g",
            servingSize = "15g",
            nutriScore = NutriScore.E,
            novaGroup = 4,
            ingredientsText = "Sucre, huile de palme, noisettes 13%, lait écrémé en poudre",
            allergens = listOf("en:milk", "en:nuts"),
            categories = emptyList(),
            nutriments = Nutriments()
        )

        val matched = matchAllergensUseCase(
            product = product,
            allergies = listOf("Lactose / Lait", "Fruits à coque", "Gluten")
        )

        assertEquals(listOf("Lactose / Lait", "Fruits à coque"), matched)
    }

    @Test
    fun `cocoa butter in dark chocolate does not trigger false positive milk allergy`() {
        val darkChocolate = Product(
            barcode = "1234567890123",
            name = "Chocolat noir 85%",
            brands = "Bio",
            imageUrl = null,
            thumbnailSmallUrl = null,
            quantity = "100g",
            servingSize = "10g",
            nutriScore = NutriScore.C,
            novaGroup = 3,
            ingredientsText = "Pâte de cacao, beurre de cacao, sucre de canne",
            allergens = emptyList(),
            categories = emptyList(),
            nutriments = Nutriments()
        )

        val matched = matchAllergensUseCase(
            product = darkChocolate,
            allergies = listOf("Lactose / Lait")
        )

        assertTrue(matched.isEmpty())
    }
}
