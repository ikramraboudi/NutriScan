package com.example.nutriscan.domain

import com.example.nutriscan.data.repositories.models.DetectedFoodData
import com.example.nutriscan.data.repositories.models.MealEntryData
import com.example.nutriscan.data.repositories.models.NutritionGoalData
import com.example.nutriscan.data.repositories.models.ProductData
import com.example.nutriscan.data.repositories.models.toDetectedFood
import com.example.nutriscan.data.repositories.models.toMealEntry
import com.example.nutriscan.data.repositories.models.toMealEntryData
import com.example.nutriscan.data.repositories.models.toNutritionGoal
import com.example.nutriscan.data.repositories.models.toNutritionGoalData
import com.example.nutriscan.data.repositories.models.toProduct
import com.example.nutriscan.domain.models.HealthScore
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.domain.models.NutriScore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests unitaires des mappers de données (data -> domain et domain -> data).
 */
class MappersTest {

    @Test
    fun `ProductData toProduct correctly maps all fields and nutriments`() {
        val productData = ProductData(
            barcode = "3017620422003",
            name = "Nutella",
            brands = "Ferrero",
            imageUrl = "https://example.com/nutella.jpg",
            thumbnailSmallUrl = "https://example.com/nutella_thumb.jpg",
            quantity = "400g",
            servingSize = "15g",
            nutriScoreGrade = "e",
            novaGroup = 4,
            ingredientsText = "Sucre, huile de palme, noisettes 13%, lait écrémé en poudre 8.7%, cacao maigre 7.4%",
            allergens = listOf("en:milk", "en:nuts"),
            categories = listOf("Pâtes à tartiner"),
            calories = 539.0,
            proteins = 6.3,
            carbs = 57.5,
            sugars = 56.3,
            fat = 30.9,
            saturatedFat = 10.6,
            fiber = 3.0,
            salt = 0.107
        )

        val healthScore = HealthScore(
            score = 15,
            label = "Mauvais",
            positivePoints = listOf("Bonne source de fibres"),
            negativePoints = listOf("Très riche en sucres")
        )

        val domainProduct = productData.toProduct(healthScore)

        assertEquals("3017620422003", domainProduct.barcode)
        assertEquals("Nutella", domainProduct.name)
        assertEquals("Ferrero", domainProduct.brands)
        assertEquals(NutriScore.E, domainProduct.nutriScore)
        assertEquals(4, domainProduct.novaGroup)
        assertEquals(539.0, domainProduct.nutriments.calories, 0.01)
        assertEquals(56.3, domainProduct.nutriments.sugars, 0.01)
        assertEquals(2, domainProduct.allergens.size)
        assertTrue(domainProduct.allergens.contains("en:milk"))
        assertNotNull(domainProduct.healthScore)
        assertEquals(15, domainProduct.healthScore?.score)
    }

    @Test
    fun `MealEntry bidirectional mapping preserves values`() {
        val originalData = MealEntryData(
            id = 42L,
            foodName = "Avocado Toast",
            mealType = "BREAKFAST",
            grams = 180.0,
            calories = 340.0,
            proteins = 9.5,
            carbs = 32.0,
            fat = 18.2,
            date = "2026-11-24",
            timestamp = 1700000000L,
            imageUrl = "https://example.com/toast.jpg"
        )

        val domainMeal = originalData.toMealEntry()

        assertEquals(42L, domainMeal.id)
        assertEquals("Avocado Toast", domainMeal.foodName)
        assertEquals(MealType.BREAKFAST, domainMeal.mealType)
        assertEquals(340.0, domainMeal.calories, 0.01)
        assertEquals(9.5, domainMeal.proteins, 0.01)

        val mappedBackData = domainMeal.toMealEntryData()

        assertEquals(originalData.id, mappedBackData.id)
        assertEquals(originalData.foodName, mappedBackData.foodName)
        assertEquals(originalData.mealType, mappedBackData.mealType)
        assertEquals(originalData.calories, mappedBackData.calories, 0.01)
        assertEquals(originalData.grams, mappedBackData.grams, 0.01)
    }

    @Test
    fun `NutritionGoal bidirectional mapping preserves values`() {
        val originalGoalData = NutritionGoalData(
            id = 1,
            dailyCalories = 2200,
            dailyProteinsGrams = 150,
            dailyCarbsGrams = 240,
            dailyFatGrams = 70,
            allergies = listOf("Gluten", "Lactose"),
            weightKg = 75.0,
            heightCm = 178.0,
            age = 28,
            gender = "MALE",
            activityLevel = "MODERATE",
            goalType = "MAINTAIN",
            notificationsEnabled = true,
            walkRemindersEnabled = false,
            waterRemindersEnabled = true,
            darkModeEnabled = false
        )

        val domainGoal = originalGoalData.toNutritionGoal()

        assertEquals(2200, domainGoal.dailyCalories)
        assertEquals(150, domainGoal.dailyProteinsGrams)
        assertEquals(2, domainGoal.allergies.size)
        assertEquals("MALE", domainGoal.gender)
        assertEquals(false, domainGoal.walkRemindersEnabled)
        assertEquals(true, domainGoal.waterRemindersEnabled)

        val mappedBackGoalData = domainGoal.toNutritionGoalData()

        assertEquals(originalGoalData.dailyCalories, mappedBackGoalData.dailyCalories)
        assertEquals(originalGoalData.dailyProteinsGrams, mappedBackGoalData.dailyProteinsGrams)
        assertEquals(originalGoalData.allergies, mappedBackGoalData.allergies)
        assertEquals(originalGoalData.activityLevel, mappedBackGoalData.activityLevel)
        assertEquals(false, mappedBackGoalData.walkRemindersEnabled)
        assertEquals(true, mappedBackGoalData.waterRemindersEnabled)
    }

    @Test
    fun `DetectedFoodData toDetectedFood maps recognition model properly`() {
        val detectedFoodData = DetectedFoodData(
            name = "Salade César au Poulet",
            grams = 250.0,
            calories = 380.0,
            proteins = 28.0,
            carbs = 12.0,
            fat = 24.0,
            confidence = 0.94
        )

        val domainDetectedFood = detectedFoodData.toDetectedFood()

        assertEquals("Salade César au Poulet", domainDetectedFood.name)
        assertEquals(250.0, domainDetectedFood.grams, 0.01)
        assertEquals(380.0, domainDetectedFood.calories, 0.01)
        assertEquals(28.0, domainDetectedFood.proteins, 0.01)
        assertEquals(0.94, domainDetectedFood.confidence, 0.001)
    }
}
