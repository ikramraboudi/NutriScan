package com.example.nutriscan.data.repositories.models

import com.example.nutriscan.domain.models.DetectedFood
import com.example.nutriscan.domain.models.HealthCondition
import com.example.nutriscan.domain.models.HealthScore
import com.example.nutriscan.domain.models.MealEntry
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.domain.models.Nutriments
import com.example.nutriscan.domain.models.NutritionGoal
import com.example.nutriscan.domain.models.NutriScore
import com.example.nutriscan.domain.models.Product
import com.example.nutriscan.domain.models.ReminderCategory
import com.example.nutriscan.domain.models.ReminderPlan
import com.example.nutriscan.domain.models.ReminderSlot

/**
 * Fonctions de mapping convertissant les modèles de repository en modèles métier (domain).
 * Garantit l'absence d'import de DTOs dans la couche domain.
 */

/** Convertit ProductData en modèle métier Product avec son score santé optionnel. */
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

/** Convertit MealEntryData vers le modèle métier MealEntry. */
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

/** Convertit le modèle métier MealEntry vers MealEntryData. */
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

/** Convertit NutritionGoalData vers le modèle métier NutritionGoal. */
fun NutritionGoalData.toNutritionGoal(): NutritionGoal {
    return NutritionGoal(
        id = id,
        userName = userName,
        dailyCalories = dailyCalories,
        dailyProteinsGrams = dailyProteinsGrams,
        dailyCarbsGrams = dailyCarbsGrams,
        dailyFatGrams = dailyFatGrams,
        allergies = allergies,
        healthConditions = healthConditions.mapNotNull { HealthCondition.fromCode(it) }.distinct(),
        weightKg = weightKg,
        heightCm = heightCm,
        age = age,
        gender = gender,
        activityLevel = activityLevel,
        goalType = goalType,
        notificationsEnabled = notificationsEnabled,
        walkRemindersEnabled = walkRemindersEnabled,
        waterRemindersEnabled = waterRemindersEnabled,
        darkModeEnabled = darkModeEnabled,
        languageCode = languageCode,
        userId = userId
    )
}

/** Convertit le modèle métier NutritionGoal vers NutritionGoalData. */
fun NutritionGoal.toNutritionGoalData(): NutritionGoalData {
    return NutritionGoalData(
        id = id,
        userName = userName,
        dailyCalories = dailyCalories,
        dailyProteinsGrams = dailyProteinsGrams,
        dailyCarbsGrams = dailyCarbsGrams,
        dailyFatGrams = dailyFatGrams,
        allergies = allergies,
        healthConditions = healthConditions.map { it.name }.distinct(),
        weightKg = weightKg,
        heightCm = heightCm,
        age = age,
        gender = gender,
        activityLevel = activityLevel,
        goalType = goalType,
        notificationsEnabled = notificationsEnabled,
        walkRemindersEnabled = walkRemindersEnabled,
        waterRemindersEnabled = waterRemindersEnabled,
        darkModeEnabled = darkModeEnabled,
        languageCode = languageCode,
        userId = userId
    )
}

/** Convertit DetectedFoodData (IA) vers le modèle métier DetectedFood. */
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

/** Convertit un créneau de rappel métier vers sa représentation data. */
fun ReminderSlot.toReminderSlotData(): ReminderSlotData {
    return ReminderSlotData(
        requestCode = requestCode,
        hourOfDay = hourOfDay,
        minute = minute,
        category = when (category) {
            ReminderCategory.MEAL -> ReminderCategoryData.MEAL
            ReminderCategory.WALK -> ReminderCategoryData.WALK
            ReminderCategory.WATER -> ReminderCategoryData.WATER
        }
    )
}

/** Convertit le plan complet des rappels métier vers ReminderPlanData. */
fun ReminderPlan.toReminderPlanData(): ReminderPlanData {
    return ReminderPlanData(
        mealRemindersEnabled = mealRemindersEnabled,
        walkRemindersEnabled = walkRemindersEnabled,
        waterRemindersEnabled = waterRemindersEnabled,
        activityLevelCode = activityLevelCode,
        languageCode = languageCode,
        walkDurationMinutes = walkConfig.durationMinutes,
        walkTargetSteps = walkConfig.targetSteps,
        walkSlots = walkConfig.slots.map { it.toReminderSlotData() },
        waterGoalMl = waterConfig.dailyGoalMl,
        consumedWaterTodayMl = waterConfig.consumedTodayMl,
        remainingWaterMl = waterConfig.remainingMl,
        waterSlots = waterConfig.slots.map { it.toReminderSlotData() }
    )
}
