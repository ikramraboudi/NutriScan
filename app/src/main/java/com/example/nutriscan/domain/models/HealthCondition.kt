package com.example.nutriscan.domain.models

/**
 * Conditions et profils de vigilance nutritionnelle sélectionnables par l'utilisateur.
 * Modèle métier pur sans dépendance Android ou Room.
 */
enum class HealthCondition {
    DIABETES,
    HYPERTENSION,
    CHOLESTEROL;

    companion object {
        /** Résout une condition depuis son code persisté en base (insensible à la casse). */
        fun fromCode(raw: String?): HealthCondition? {
            if (raw.isNullOrBlank()) return null
            return entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) }
        }
    }
}

/**
 * Alerte de vigilance nutritionnelle générée lorsqu'un produit dépasse le seuil
 * associé à une condition de santé active dans le profil utilisateur.
 */
data class HealthConditionAlert(
    val condition: HealthCondition,
    val observedValuePer100g: Double,
    val thresholdPer100g: Double
)
