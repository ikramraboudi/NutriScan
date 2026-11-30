package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.domain.models.HealthCondition
import com.example.nutriscan.domain.models.NutriScore
import com.example.nutriscan.domain.models.Nutriments
import com.example.nutriscan.domain.models.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests unitaires vérifiant l'évaluation stricte des seuils nutritionnels
 * pour Diabète (> 12 g sucres), Hypertension (> 1,2 g sel) et Cholestérol (> 5 g graisses saturées).
 */
class EvaluateHealthConditionAlertsUseCaseTest {

    private val useCase = EvaluateHealthConditionAlertsUseCase()

    private fun productWith(
        sugars: Double = 0.0,
        salt: Double = 0.0,
        saturatedFat: Double = 0.0
    ) = Product(
        barcode = "3017620422003",
        name = "Produit Test",
        brands = "NutriTest",
        imageUrl = null,
        thumbnailSmallUrl = null,
        quantity = "100g",
        servingSize = "30g",
        nutriScore = NutriScore.C,
        novaGroup = 3,
        ingredientsText = "",
        allergens = emptyList(),
        categories = emptyList(),
        nutriments = Nutriments(
            calories = 250.0,
            proteins = 5.0,
            carbs = 30.0,
            sugars = sugars,
            fat = 10.0,
            saturatedFat = saturatedFat,
            fiber = 2.0,
            salt = salt
        )
    )

    /** Vérifie le déclenchement strict pour DIABETES au-delà de 12 g/100g de sucres. */
    @Test
    fun `triggers DIABETES alert only when sugars strictly exceed 12g per 100g`() {
        val atThreshold = productWith(sugars = 12.0)
        assertTrue(useCase(atThreshold, listOf(HealthCondition.DIABETES)).isEmpty())

        val aboveThreshold = productWith(sugars = 14.5)
        val alerts = useCase(aboveThreshold, listOf(HealthCondition.DIABETES))
        assertEquals(1, alerts.size)
        assertEquals(HealthCondition.DIABETES, alerts.first().condition)
        assertEquals(14.5, alerts.first().observedValuePer100g, 0.001)
    }

    /** Vérifie le déclenchement strict pour HYPERTENSION au-delà de 1,2 g/100g de sel. */
    @Test
    fun `triggers HYPERTENSION alert only when salt strictly exceeds 1_2g per 100g`() {
        val atThreshold = productWith(salt = 1.2)
        assertTrue(useCase(atThreshold, listOf(HealthCondition.HYPERTENSION)).isEmpty())

        val aboveThreshold = productWith(salt = 1.8)
        val alerts = useCase(aboveThreshold, listOf(HealthCondition.HYPERTENSION))
        assertEquals(1, alerts.size)
        assertEquals(HealthCondition.HYPERTENSION, alerts.first().condition)
        assertEquals(1.8, alerts.first().observedValuePer100g, 0.001)
    }

    /** Vérifie le déclenchement strict pour CHOLESTEROL au-delà de 5 g/100g de graisses saturées. */
    @Test
    fun `triggers CHOLESTEROL alert only when saturated fat strictly exceeds 5g per 100g`() {
        val atThreshold = productWith(saturatedFat = 5.0)
        assertTrue(useCase(atThreshold, listOf(HealthCondition.CHOLESTEROL)).isEmpty())

        val aboveThreshold = productWith(saturatedFat = 7.2)
        val alerts = useCase(aboveThreshold, listOf(HealthCondition.CHOLESTEROL))
        assertEquals(1, alerts.size)
        assertEquals(HealthCondition.CHOLESTEROL, alerts.first().condition)
        assertEquals(7.2, alerts.first().observedValuePer100g, 0.001)
    }

    /** Vérifie que seules les conditions cochées génèrent des alertes, sans doublons. */
    @Test
    fun `evaluates multiple checked conditions and ignores unchecked conditions`() {
        val richProduct = productWith(sugars = 22.0, salt = 2.0, saturatedFat = 9.0)

        val selectedOnly = useCase(
            richProduct,
            listOf(HealthCondition.DIABETES, HealthCondition.CHOLESTEROL, HealthCondition.DIABETES)
        )
        assertEquals(
            listOf(HealthCondition.DIABETES, HealthCondition.CHOLESTEROL),
            selectedOnly.map { it.condition }
        )

        assertTrue(useCase(richProduct, emptyList()).isEmpty())
        assertTrue(useCase(null, HealthCondition.entries).isEmpty())
    }
}
