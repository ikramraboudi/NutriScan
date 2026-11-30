package com.example.nutriscan.domain.models

/**
 * Types de repas de la journée.
 */
enum class MealType(val displayName: String) {
    BREAKFAST("Petit-déjeuner"),
    LUNCH("Déjeuner"),
    DINNER("Dîner"),
    SNACK("Collation");

    companion object {
        /** Convertit une chaîne persistée en MealType (SNACK par défaut). */
        fun fromString(type: String?): MealType {
            return entries.firstOrNull { it.name.equals(type, ignoreCase = true) } ?: SNACK
        }
    }
}
