package com.example.nutriscan.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.nutriscan.R
import com.example.nutriscan.domain.models.HealthCondition
import java.util.Locale

/**
 * Traduit les clés canoniques d'allergènes stockées en base vers la langue courante de l'interface.
 */
@Composable
fun localizedAllergyLabel(canonicalKey: String): String {
    return when (canonicalKey) {
        "Gluten" -> stringResource(R.string.allergy_gluten)
        "Lactose / Lait" -> stringResource(R.string.allergy_milk)
        "Arachides" -> stringResource(R.string.allergy_peanuts)
        "Fruits à coque" -> stringResource(R.string.allergy_tree_nuts)
        "Œufs" -> stringResource(R.string.allergy_eggs)
        "Soja" -> stringResource(R.string.allergy_soy)
        "Poisson" -> stringResource(R.string.allergy_fish)
        "Crustacés" -> stringResource(R.string.allergy_crustaceans)
        "Sésame" -> stringResource(R.string.allergy_sesame)
        "Moutarde" -> stringResource(R.string.allergy_mustard)
        else -> canonicalKey
    }
}

/**
 * Abrège un nom de jour de façon lisible même en arabe (où la plupart des jours commencent par "ال").
 */
fun shortDayAbbreviation(rawDayLabel: String): String {
    val trimmed = rawDayLabel.trim()
    if (trimmed.isEmpty()) return ""
    val isArabic = Locale.getDefault().language.equals("ar", ignoreCase = true) ||
        trimmed.any { it in '\u0600'..'\u06FF' }
    if (isArabic) {
        val withoutAl = trimmed.removePrefix("ال")
        return withoutAl.take(2)
    }
    return trimmed.take(2)
}

/**
 * Traduit le code de niveau d'activité physique vers son libellé localisé.
 */
@Composable
fun localizedActivityLabel(activityCode: String): String {
    return when (activityCode.trim().uppercase()) {
        "SEDENTARY", "SÉDENTAIRE" -> stringResource(R.string.activity_sedentary)
        "LIGHT", "LÉGER" -> stringResource(R.string.activity_light)
        "MODERATE", "MODÉRÉ" -> stringResource(R.string.activity_moderate)
        "VERY_ACTIVE", "TRÈS ACTIF", "INTENSE" -> stringResource(R.string.activity_very_active)
        "EXTRA_ACTIVE" -> stringResource(R.string.activity_extra_active)
        else -> stringResource(R.string.activity_moderate)
    }
}

/**
 * Traduit une condition de santé nutritionnelle vers son libellé localisé (FR / EN / AR).
 */
@Composable
fun localizedHealthConditionLabel(condition: HealthCondition): String {
    return when (condition) {
        HealthCondition.DIABETES -> stringResource(R.string.health_condition_diabetes)
        HealthCondition.HYPERTENSION -> stringResource(R.string.health_condition_hypertension)
        HealthCondition.CHOLESTEROL -> stringResource(R.string.health_condition_cholesterol)
    }
}
