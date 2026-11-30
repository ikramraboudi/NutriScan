package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.domain.models.HealthCondition
import com.example.nutriscan.domain.models.HealthConditionAlert
import com.example.nutriscan.domain.models.Product
import javax.inject.Inject

/**
 * Use case évaluant les dépassements de seuils nutritionnels pour 100 g selon les
 * conditions de santé activées par l'utilisateur (Diabète, Hypertension, Cholestérol).
 * Génère uniquement des repères de vigilance distincts des alertes allergènes.
 */
class EvaluateHealthConditionAlertsUseCase @Inject constructor() {

    /** Retourne la liste des alertes de vigilance déclenchées pour [product] et [conditions]. */
    operator fun invoke(
        product: Product?,
        conditions: List<HealthCondition>
    ): List<HealthConditionAlert> {
        if (product == null || conditions.isEmpty()) return emptyList()

        val alerts = mutableListOf<HealthConditionAlert>()
        val nutriments = product.nutriments
        val activeConditions = conditions.distinct()

        activeConditions.forEach { condition ->
            when (condition) {
                HealthCondition.DIABETES -> {
                    if (nutriments.sugars > DIABETES_SUGARS_THRESHOLD_100G) {
                        alerts.add(
                            HealthConditionAlert(
                                condition = HealthCondition.DIABETES,
                                observedValuePer100g = nutriments.sugars,
                                thresholdPer100g = DIABETES_SUGARS_THRESHOLD_100G
                            )
                        )
                    }
                }
                HealthCondition.HYPERTENSION -> {
                    if (nutriments.salt > HYPERTENSION_SALT_THRESHOLD_100G) {
                        alerts.add(
                            HealthConditionAlert(
                                condition = HealthCondition.HYPERTENSION,
                                observedValuePer100g = nutriments.salt,
                                thresholdPer100g = HYPERTENSION_SALT_THRESHOLD_100G
                            )
                        )
                    }
                }
                HealthCondition.CHOLESTEROL -> {
                    if (nutriments.saturatedFat > CHOLESTEROL_SATURATED_FAT_THRESHOLD_100G) {
                        alerts.add(
                            HealthConditionAlert(
                                condition = HealthCondition.CHOLESTEROL,
                                observedValuePer100g = nutriments.saturatedFat,
                                thresholdPer100g = CHOLESTEROL_SATURATED_FAT_THRESHOLD_100G
                            )
                        )
                    }
                }
            }
        }

        return alerts
    }

    companion object {
        const val DIABETES_SUGARS_THRESHOLD_100G = 12.0
        const val HYPERTENSION_SALT_THRESHOLD_100G = 1.2
        const val CHOLESTEROL_SATURATED_FAT_THRESHOLD_100G = 5.0
    }
}
