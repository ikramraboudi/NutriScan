package com.example.nutriscan.ui.scan

import com.example.nutriscan.ui.scan.ui_elements.NutritionLabelOcrAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Tests unitaires validant l'analyse et le parsing des étiquettes et tableaux nutritionnels
 * par NutritionLabelOcrAnalyzer (support français, anglais, et fallback Atwater).
 */
class NutritionLabelOcrAnalyzerTest {

    @Test
    fun `parseNutritionText with French nutrition table extracts all macros correctly`() {
        val text = """
            VALEURS NUTRITIONNELLES MOYENNES Pour 100g :
            Énergie : 1520 kJ / 363 kcal
            Matières grasses : 12.5 g
            dont acides gras saturés : 2.4 g
            Glucides : 55.0 g
            dont sucres : 18.2 g
            Fibres alimentaires : 4.5 g
            Protéines : 8.1 g
            Sel : 0.65 g
        """.trimIndent()

        val result = NutritionLabelOcrAnalyzer.parseNutritionText(text)

        assertNotNull(result)
        assertEquals(363.0, result!!.calories, 0.1)
        assertEquals(12.5, result.fat, 0.1)
        assertEquals(2.4, result.saturatedFat, 0.1)
        assertEquals(55.0, result.carbs, 0.1)
        assertEquals(18.2, result.sugars, 0.1)
        assertEquals(4.5, result.fiber, 0.1)
        assertEquals(8.1, result.proteins, 0.1)
        assertEquals(0.65, result.salt, 0.01)
    }

    @Test
    fun `parseNutritionText with English nutrition label extracts all macros correctly`() {
        val text = """
            Nutrition Facts
            Serving size 100g
            Amount per serving
            Calories 250 kcal
            Total Fat 9g
            Saturated Fat 1.5g
            Carbohydrates 34g
            Sugars 12g
            Dietary Fiber 3g
            Protein 6g
            Sodium 0.2g
        """.trimIndent()

        val result = NutritionLabelOcrAnalyzer.parseNutritionText(text)

        assertNotNull(result)
        assertEquals(250.0, result!!.calories, 0.1)
        assertEquals(9.0, result.fat, 0.1)
        assertEquals(1.5, result.saturatedFat, 0.1)
        assertEquals(34.0, result.carbs, 0.1)
        assertEquals(12.0, result.sugars, 0.1)
        assertEquals(3.0, result.fiber, 0.1)
        assertEquals(6.0, result.proteins, 0.1)
        assertEquals(0.5, result.salt, 0.05) // 0.2g sodium * 2.5 = 0.5g salt
    }

    @Test
    fun `parseNutritionText with Atwater fallback calculates calories when missing`() {
        val text = """
            Matières grasses: 10g
            Glucides: 20g
            Protéines: 10g
        """.trimIndent()

        val result = NutritionLabelOcrAnalyzer.parseNutritionText(text)

        assertNotNull(result)
        assertEquals(10.0, result!!.fat, 0.1)
        assertEquals(20.0, result.carbs, 0.1)
        assertEquals(10.0, result.proteins, 0.1)
        // Atwater: 10 * 9 + 20 * 4 + 10 * 4 = 90 + 80 + 40 = 210 kcal
        assertEquals(210.0, result.calories, 0.1)
    }

    @Test
    fun `parseNutritionText returns null for non-nutrition text`() {
        val text = """
            Ingrédients : Farine de blé, eau, levure, sel.
            Peut contenir des traces de soja et de fruits à coque.
            Fabriqué en France par NutriScan SAS.
        """.trimIndent()

        val result = NutritionLabelOcrAnalyzer.parseNutritionText(text)

        assertNull(result)
    }

    @Test
    fun `parseNutritionText with multi-column portion before 100g extracts 100g column`() {
        val text = """
            Valeurs nutritionnelles   Par portion (30g)   Pour 100g
            Énergie                   109 kcal            363 kcal
            Matières grasses          2.1 g               7.0 g
            Glucides                  17.4 g              58.0 g
            Protéines                 3.9 g               13.0 g
            Sel                       0.12 g              0.40 g
        """.trimIndent()

        val result = NutritionLabelOcrAnalyzer.parseNutritionText(text)

        assertNotNull(result)
        assertEquals(363.0, result!!.calories, 0.1)
        assertEquals(7.0, result.fat, 0.1)
        assertEquals(58.0, result.carbs, 0.1)
        assertEquals(13.0, result.proteins, 0.1)
        assertEquals(0.40, result.salt, 0.01)
    }
}
