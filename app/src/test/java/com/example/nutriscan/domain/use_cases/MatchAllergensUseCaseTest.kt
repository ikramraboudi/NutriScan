package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.domain.models.DetectedFood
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

    @Test
    fun `matches detected meal food names against profile allergies`() {
        val foods = listOf(
            DetectedFood(name = "Omelette au fromage", grams = 180.0, calories = 280.0, proteins = 18.0, carbs = 2.0, fat = 21.0, confidence = 0.92),
            DetectedFood(name = "Salade verte", grams = 90.0, calories = 25.0, proteins = 1.5, carbs = 3.0, fat = 0.4, confidence = 0.96)
        )

        val matched = matchAllergensUseCase(
            detectedFoods = foods,
            allergies = listOf("Lactose / Lait", "Arachides")
        )

        assertEquals(listOf("Lactose / Lait"), matched)
    }

    @Test
    fun `non-allergenic detected meal returns empty list`() {
        val foods = listOf(
            DetectedFood(name = "Poulet grillé et riz basmati", grams = 320.0, calories = 460.0, proteins = 38.0, carbs = 52.0, fat = 8.0, confidence = 0.95)
        )

        val matched = matchAllergensUseCase(
            detectedFoods = foods,
            allergies = listOf("Gluten", "Lactose / Lait", "Arachides")
        )

        assertTrue(matched.isEmpty())
    }
}
