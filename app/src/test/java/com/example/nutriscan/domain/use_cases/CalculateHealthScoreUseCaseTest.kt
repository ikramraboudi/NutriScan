package com.example.nutriscan.domain.use_cases

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests unitaires du calcul du Health Score selon le Nutri-Score, NOVA et l'équilibre nutritionnel.
 */
class CalculateHealthScoreUseCaseTest {

    private lateinit var calculateHealthScoreUseCase: CalculateHealthScoreUseCase

    @Before
    fun setUp() {
        calculateHealthScoreUseCase = CalculateHealthScoreUseCase()
    }

    @Test
    fun `healthy food returns excellent score and positive reasons`() {
        val result = calculateHealthScoreUseCase(
            nutriScoreGrade = "A",
            novaGroup = 1,
            calories = 120.0,
            sugars = 2.0,
            saturatedFat = 1.0,
            fiber = 5.0,
            proteins = 12.0
        )

        assertEquals(100, result.score)
        assertEquals("Excellent", result.label)
        assertTrue(result.positivePoints.any { it.contains("Nutri-Score A") })
        assertTrue(result.positivePoints.any { it.contains("NOVA 1") })
        assertTrue(result.positivePoints.any { it.contains("fibres") })
        assertTrue(result.positivePoints.any { it.contains("protéines") })
        assertTrue(result.negativePoints.isEmpty())
    }

    @Test
    fun `junk food returns low score and negative warnings`() {
        val result = calculateHealthScoreUseCase(
            nutriScoreGrade = "E",
            novaGroup = 4,
            calories = 520.0,
            sugars = 45.0,
            saturatedFat = 12.0,
            fiber = 0.5,
            proteins = 2.0
        )

        assertEquals(0, result.score)
        assertEquals("Mauvais", result.label)
        assertTrue(result.negativePoints.any { it.contains("Nutri-Score E") })
        assertTrue(result.negativePoints.any { it.contains("NOVA 4") })
        assertTrue(result.negativePoints.any { it.contains("sucres") })
        assertTrue(result.negativePoints.any { it.contains("graisses saturées") })
        assertTrue(result.positivePoints.isEmpty())
    }

    @Test
    fun `average food returns intermediate score`() {
        val result = calculateHealthScoreUseCase(
            nutriScoreGrade = "B",
            novaGroup = 2,
            calories = 200.0,
            sugars = 4.0,
            saturatedFat = 1.0,
            fiber = 2.0,
            proteins = 4.0
        )

        // B: 48, NOVA 2: +5 = 53, sugars <= 5: +5 = 58, satFat <= 1.5: +5 = 63
        assertEquals(63, result.score)
        assertEquals("Bon", result.label)
    }

    @Test
    fun `unknown product with null values falls back safely without crash`() {
        val result = calculateHealthScoreUseCase(
            nutriScoreGrade = null,
            novaGroup = null,
            calories = 0.0,
            sugars = -1.0,
            saturatedFat = -1.0,
            fiber = 0.0,
            proteins = 0.0
        )

        // Default base score 30
        assertEquals(30, result.score)
        assertEquals("Mauvais", result.label)
    }
}
