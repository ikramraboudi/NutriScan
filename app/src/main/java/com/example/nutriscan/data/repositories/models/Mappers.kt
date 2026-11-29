package com.example.nutriscan.data.repositories.models

import com.example.nutriscan.domain.models.DetectedFood
import com.example.nutriscan.domain.models.HealthScore
import com.example.nutriscan.domain.models.MealEntry
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.domain.models.Nutriments
import com.example.nutriscan.domain.models.NutritionGoal
import com.example.nutriscan.domain.models.NutriScore
import com.example.nutriscan.domain.models.Product

/**
 * Fonctions de mapping convertissant les modèles de repository en modèles métier (domain).
 * Garantit l'absence d'import de DTOs dans la couche domain.
 */

fun ProductData.toProduct(healthScore: HealthScore? = null): Product {
    return Product(
        barcode = barcode,
        name = name,
        brands = brands,
        imageUrl = imageUrl,
        thumbnailSmallUrl = thumbnailSmallUrl,
        quantity = quantity,
        servingSize = servingSize,
        nutriScore = NutriScore.fromString(nutriScoreGrade),
        novaGroup = novaGroup,
        ingredientsText = ingredientsText,
        allergens = allergens,
        categories = categories,
        nutriments = Nutriments(
            calories = calories,
            proteins = proteins,
            carbs = carbs,
            sugars = sugars,
            fat = fat,
            saturatedFat = saturatedFat,
            fiber = fiber,
            salt = salt
        ),
        healthScore = healthScore
    )
}

fun MealEntryData.toMealEntry(): MealEntry {
    return MealEntry(
        id = id,
        foodName = foodName,
        mealType = MealType.fromString(mealType),
        grams = grams,
        calories = calories,
        proteins = proteins,
        carbs = carbs,
        fat = fat,
        date = date,
        timestamp = timestamp,
        imageUrl = imageUrl,
        userId = userId
    )
}

fun MealEntry.toMealEntryData(): MealEntryData {
    return MealEntryData(
        id = id,
        foodName = foodName,
        mealType = mealType.name,
        grams = grams,
        calories = calories,
        proteins = proteins,
        carbs = carbs,
        fat = fat,
        date = date,
        timestamp = timestamp,
        imageUrl = imageUrl,
        userId = userId
    )
}

fun NutritionGoalData.toNutritionGoal(): NutritionGoal {
    return NutritionGoal(
        id = id,
        userName = userName,
        dailyCalories = dailyCalories,
        dailyProteinsGrams = dailyProteinsGrams,
        dailyCarbsGrams = dailyCarbsGrams,
        dailyFatGrams = dailyFatGrams,
        allergies = allergies,
        weightKg = weightKg,
        heightCm = heightCm,
        age = age,
        gender = gender,
        activityLevel = activityLevel,
        goalType = goalType,
        notificationsEnabled = notificationsEnabled,
        darkModeEnabled = darkModeEnabled,
        languageCode = languageCode,
        userId = userId
    )
}

fun NutritionGoal.toNutritionGoalData(): NutritionGoalData {
    return NutritionGoalData(
        id = id,
        userName = userName,
        dailyCalories = dailyCalories,
        dailyProteinsGrams = dailyProteinsGrams,
        dailyCarbsGrams = dailyCarbsGrams,
        dailyFatGrams = dailyFatGrams,
        allergies = allergies,
        weightKg = weightKg,
        heightCm = heightCm,
        age = age,
        gender = gender,
        activityLevel = activityLevel,
        goalType = goalType,
        notificationsEnabled = notificationsEnabled,
        darkModeEnabled = darkModeEnabled,
        languageCode = languageCode,
        userId = userId
    )
}

fun DetectedFoodData.toDetectedFood(): DetectedFood {
    return DetectedFood(
        name = name,
        grams = grams,
        calories = calories,
        proteins = proteins,
        carbs = carbs,
        fat = fat,
        confidence = confidence
    )
}
