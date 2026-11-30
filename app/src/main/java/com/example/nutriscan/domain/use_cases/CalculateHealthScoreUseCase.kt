package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.domain.models.HealthScore
import javax.inject.Inject

/**
 * Use case de calcul du Health Score (0–100) combinant le Nutri-Score, le groupe NOVA
 * et les ratios nutritionnels (fibres, protéines, sucres, graisses saturées).
 * Logique métier pure, sans effet de bord et 100% testable unitairement.
 */
class CalculateHealthScoreUseCase @Inject constructor() {

    /** Calcule le score santé global (0..100) avec points positifs et alertes. */
    operator fun invoke(
        nutriScoreGrade: String?,
        novaGroup: Int?,
        calories: Double,
        sugars: Double,
        saturatedFat: Double,
        fiber: Double,
        proteins: Double
    ): HealthScore {
        val positives = mutableListOf<String>()
        val negatives = mutableListOf<String>()

        // 1. Contribution du Nutri-Score (base 0 à 60 points)
        var score = when (nutriScoreGrade?.trim()?.uppercase()) {
            "A" -> {
                positives.add("Excellent profil nutritionnel (Nutri-Score A)")
                60
            }
            "B" -> {
                positives.add("Bon profil nutritionnel (Nutri-Score B)")
                48
            }
            "C" -> {
                36
            }
            "D" -> {
                negatives.add("Profil nutritionnel moyen (Nutri-Score D)")
                20
            }
            "E" -> {
                negatives.add("Profil nutritionnel dégradé (Nutri-Score E)")
                5
            }
            else -> 30
        }

        // 2. Degré de transformation alimentaire NOVA (-15 à +10 points)
        when (novaGroup) {
            1 -> {
                score += 10
                positives.add("Aliment brut ou peu transformé (NOVA 1)")
            }
            2 -> {
                score += 5
                positives.add("Ingrédient culinaire simple (NOVA 2)")
            }
            3 -> {
                // Neutre (transformé)
            }
            4 -> {
                score -= 15
                negatives.add("Aliment ultra-transformé (NOVA 4)")
            }
        }

        // 3. Équilibre des nutriments (+/- 30 points)
        if (fiber >= 3.0) {
            score += 10
            positives.add("Riche en fibres (${fiber}g/100g)")
        }

        if (proteins >= 8.0) {
            score += 10
            positives.add("Bonne source de protéines (${proteins}g/100g)")
        }

        if (sugars <= 5.0 && sugars >= 0.0) {
            score += 5
            positives.add("Faible teneur en sucres (${sugars}g/100g)")
        } else if (sugars >= 15.0) {
            score -= 10
            negatives.add("Teneur élevée en sucres (${sugars}g/100g)")
        }

        if (saturatedFat <= 1.5 && saturatedFat >= 0.0) {
            score += 5
            positives.add("Faible en acides gras saturés (${saturatedFat}g/100g)")
        } else if (saturatedFat >= 5.0) {
            score -= 10
            negatives.add("Riche en graisses saturées (${saturatedFat}g/100g)")
        }

        if (calories in 1.0..150.0) {
            score += 5
            positives.add("Apport calorique modéré (${calories.toInt()} kcal/100g)")
        } else if (calories >= 450.0) {
            score -= 10
            negatives.add("Très dense en calories (${calories.toInt()} kcal/100g)")
        }

        // Ajustement final entre 0 et 100
        val finalScore = score.coerceIn(0, 100)

        val label = when {
            finalScore >= 80 -> "Excellent"
            finalScore >= 60 -> "Bon"
            finalScore >= 40 -> "Médiocre"
            else -> "Mauvais"
        }

        return HealthScore(
            score = finalScore,
            label = label,
            positivePoints = positives,
            negativePoints = negatives
        )
    }
}
